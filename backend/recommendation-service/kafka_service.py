import json
import os
import time
import logging
from kafka import KafkaConsumer, KafkaProducer
import numpy as np
import threading
import signal
import sys
import redis
import hashlib
from hybrid import (
    hybrid_recommendations,
    content_based_recommendations,
    collaborative_recommendations,
)


# Setup logging
logging.basicConfig(
    format="%(asctime)s - %(name)s - %(levelname)s - %(message)s", level=logging.INFO
)
logger = logging.getLogger("recommendation-service")


class NumpyEncoder(json.JSONEncoder):
    """Custom encoder for numpy data types"""

    def default(self, obj):
        if isinstance(obj, np.integer):
            return int(obj)
        elif isinstance(obj, np.floating):
            return float(obj)
        elif isinstance(obj, np.ndarray):
            return obj.tolist()
        return super(NumpyEncoder, self).default(obj)


class RecommendationService:
    def __init__(self):
        # Initialize Kafka connection details from environment variables
        self.bootstrap_servers = os.getenv(
            "KAFKA_BOOTSTRAP_SERVERS", "kafka:9092"
        )
        self.request_topic = os.getenv("REQUEST_TOPIC", "recommendation-requests")
        self.response_topic = os.getenv("RESPONSE_TOPIC", "recommendation-responses")
        self.group_id = os.getenv("GROUP_ID", "recommendation-service-group")
        self.health_port = int(os.getenv("HEALTH_CHECK_PORT", "8085"))

        # Redis configuration
        self.redis_host = os.getenv("REDIS_HOST", "redis")
        self.redis_port = int(os.getenv("REDIS_PORT", 6379))
        self.redis_password = os.getenv("REDIS_PASSWORD", "bku@??hcmut")
        self.redis_db = int(os.getenv("REDIS_DB", 0))
        self.cache_ttl = int(os.getenv("REDIS_CACHE_TTL", 3600))  # 1 hour by default

        # Initialize Redis client
        try:
            self.redis = redis.Redis(
                host=self.redis_host,
                port=self.redis_port,
                password=self.redis_password,
                db=self.redis_db,
                decode_responses=False,  # Keep bytes response for compatibility with JSON
            )
            logger.info(f"Connected to Redis at {self.redis_host}:{self.redis_port}")
        except Exception as e:
            logger.error(f"Failed to initialize Redis: {e}", exc_info=True)
            self.redis = None

        logger.info("Initializing recommendation models...")
        try:
            # Placeholder for actual model initialization
            # In a real implementation, you would load your ML models here
            logger.info("Models initialized successfully")
        except Exception as e:
            logger.error(f"Error initializing models: {e}", exc_info=True)

        # Initialize Kafka producer
        try:
            # Check if authentication is needed (for external Kafka)
            kafka_username = os.getenv("KAFKA_USERNAME", "")
            kafka_password = os.getenv("KAFKA_PASSWORD", "")
            
            producer_config = {
                "bootstrap_servers": self.bootstrap_servers,
                "api_version": (2, 5, 0),
                "value_serializer": lambda v: json.dumps(v, cls=NumpyEncoder).encode("utf-8"),
            }
            
            # Only add SASL config if credentials are provided (for external Kafka)
            if kafka_username and kafka_password:
                producer_config.update({
                    "security_protocol": "SASL_PLAINTEXT",
                    "sasl_mechanism": "PLAIN",
                    "sasl_plain_username": kafka_username,
                    "sasl_plain_password": kafka_password,
                })
                logger.info("Using SASL authentication for Kafka producer")
            else:
                logger.info("Using PLAINTEXT connection for Kafka producer (local mode)")
                
            self.producer = KafkaProducer(**producer_config)
            logger.info(f"Kafka producer connected to {self.bootstrap_servers}")
        except Exception as e:
            logger.error(f"Failed to initialize Kafka producer: {e}", exc_info=True)
            self.producer = None

        # Initialize Kafka consumer
        try:
            consumer_config = {
                "bootstrap_servers": self.bootstrap_servers,
                "api_version": (2, 5, 0),
                "auto_offset_reset": "latest",
                "enable_auto_commit": True,
                "group_id": self.group_id,
                "value_deserializer": lambda x: json.loads(x.decode("utf-8")),
                "heartbeat_interval_ms": 3000,
                "session_timeout_ms": 30000,
                "max_poll_interval_ms": 300000,
            }
            
            # Only add SASL config if credentials are provided (for external Kafka)
            if kafka_username and kafka_password:
                consumer_config.update({
                    "security_protocol": "SASL_PLAINTEXT",
                    "sasl_mechanism": "PLAIN",
                    "sasl_plain_username": kafka_username,
                    "sasl_plain_password": kafka_password,
                })
                logger.info("Using SASL authentication for Kafka consumer")
            else:
                logger.info("Using PLAINTEXT connection for Kafka consumer (local mode)")
            
            self.consumer = KafkaConsumer(
                self.request_topic,
                **consumer_config
            )
            logger.info(
                f"Kafka consumer connected to {self.bootstrap_servers}, listening on {self.request_topic}"
            )
        except Exception as e:
            logger.error(f"Failed to initialize Kafka consumer: {e}", exc_info=True)
            self.consumer = None

        # Setup graceful shutdown
        self.running = True
        self.consumer_thread = None
        signal.signal(signal.SIGINT, self.handle_signal)
        signal.signal(signal.SIGTERM, self.handle_signal)

        # Start HTTP server for health checks
        self.start_health_server()

    def handle_signal(self, signum, frame):
        """Handle termination signals"""
        logger.info(f"Received signal {signum}. Shutting down...")
        self.running = False

        # Close Kafka connections
        if self.producer:
            self.producer.close()
        if self.consumer:
            self.consumer.close()

        sys.exit(0)

    def generate_cache_key(self, *args):
        """Generate a cache key from arguments"""
        key_string = ":".join(str(arg) for arg in args)
        return hashlib.md5(key_string.encode("utf-8")).hexdigest()

    def get_from_cache(self, key):
        """Get data from Redis cache if available"""
        if not self.redis:
            return None

        try:
            cached_data = self.redis.get(key)
            if cached_data:
                logger.info(f"Cache hit for key: {key}")
                return json.loads(cached_data)
            return None
        except Exception as e:
            logger.warning(f"Error retrieving from cache: {e}")
            return None

    def save_to_cache(self, key, data):
        """Save data to Redis cache"""
        if not self.redis:
            return

        try:
            self.redis.setex(key, self.cache_ttl, json.dumps(data, cls=NumpyEncoder))
            logger.info(f"Saved to cache with key: {key}, TTL: {self.cache_ttl}s")
        except Exception as e:
            logger.warning(f"Error saving to cache: {e}")

    def start_health_server(self):
        """Start a simple HTTP server for health checks"""
        from http.server import HTTPServer, BaseHTTPRequestHandler
        import threading

        class HealthHandler(BaseHTTPRequestHandler):
            def __init__(self_handler, *args, **kwargs):
                self_handler.service = self  # Give handler access to service instance
                super().__init__(*args, **kwargs)

            def do_GET(self_handler):
                if self_handler.path == "/health":
                    # Check Redis connection
                    redis_status = "UP"
                    try:
                        if self_handler.service.redis:
                            self_handler.service.redis.ping()
                        else:
                            redis_status = "DOWN"
                    except:
                        redis_status = "DOWN"

                    self_handler.send_response(200)
                    self_handler.send_header("Content-type", "application/json")
                    self_handler.end_headers()
                    health_data = {
                        "status": "UP",
                        "components": {
                            "redis": redis_status,
                            "kafka": (
                                "UP"
                                if self_handler.service.producer
                                and self_handler.service.consumer
                                else "DOWN"
                            ),
                        },
                        "timestamp": time.time(),
                    }
                    self_handler.wfile.write(json.dumps(health_data).encode())
                else:
                    self_handler.send_response(404)
                    self_handler.end_headers()

            def log_message(self, format, *args):
                # Suppress logs for health checks to avoid cluttering
                pass

        def run_server():
            try:
                server = HTTPServer(
                    ("0.0.0.0", self.health_port),
                    lambda *args, **kwargs: HealthHandler(*args, **kwargs),
                )
                logger.info(f"Health check server running on port {self.health_port}")
                server.serve_forever()
            except Exception as e:
                logger.error(f"Error starting health server: {e}")

        # Run server in a separate thread
        thread = threading.Thread(target=run_server, daemon=True)
        thread.start()

    def start(self):
        """Start the recommendation service"""
        # Start consumer in a separate thread
        self.consumer_thread = threading.Thread(target=self.consume_messages)
        self.consumer_thread.daemon = True
        self.consumer_thread.start()

        logger.info(f"Recommendation service started")

        # Keep main thread alive
        while self.running:
            try:
                time.sleep(1)
            except:
                break

    def consume_messages(self):
        """Process recommendation requests from Kafka"""
        if not self.consumer:
            logger.error("Kafka consumer not initialized. Cannot process messages.")
            return

        try:
            for message in self.consumer:
                if not self.running:
                    break

                try:
                    request_data = message.value
                    logger.info(f"Received request: {request_data}")

                    request_id = request_data.get("request_id")
                    request_type = request_data.get("type", "hybrid")

                    user_id_str = request_data.get("user_id")
                    if user_id_str is not None:
                        user_id = int("".join(filter(str.isdigit, user_id_str)))
                    else:  # Default to user ID 1
                        user_id = None

                    novel_title = request_data.get("novel_title")
                    limit = request_data.get("limit")

                    # Try to get recommendations from cache first
                    cache_key = self.generate_cache_key(
                        request_type, user_id, novel_title, limit
                    )
                    cached_recommendations = self.get_from_cache(cache_key)

                    if cached_recommendations:
                        recommendations = cached_recommendations
                        logger.info(
                            f"Using cached recommendations for request {request_id}"
                        )
                    else:
                        # Process different types of recommendation requests
                        if request_type == "similar-novels":
                            recommendations = self.get_similar_novels(
                                novel_title, limit
                            )
                        elif request_type == "user-based":
                            recommendations = self.get_user_recommendations(
                                user_id, limit
                            )
                        else:
                            # Default hybrid approach
                            recommendations = self.get_hybrid_recommendations(
                                user_id, novel_title, limit
                            )

                        # Save results to cache
                        self.save_to_cache(cache_key, recommendations)

                    # Send response back
                    response = {
                        "request_id": request_id,
                        "recommendations": recommendations,
                        "timestamp": int(time.time()),
                        "cached": cached_recommendations is not None,
                    }

                    if self.producer:
                        self.producer.send(
                            self.response_topic,
                            key=str(request_id).encode("utf-8") if request_id else None,
                            value=response,
                        )
                        logger.info(
                            f"Sent recommendations for request {request_id}, found {len(recommendations)} items"
                        )
                    else:
                        logger.error(
                            "Kafka producer not available. Cannot send response."
                        )

                except Exception as e:
                    logger.error(f"Error processing request: {e}", exc_info=True)
                    # Send error response if possible
                    if "request_id" in locals() and self.producer:
                        error_response = {
                            "request_id": request_id,
                            "error": str(e),
                            "timestamp": int(time.time()),
                        }
                        self.producer.send(self.response_topic, value=error_response)
        except Exception as e:
            if self.running:  # Only log if not in shutdown
                logger.error(f"Consumer thread error: {e}", exc_info=True)

    def get_hybrid_recommendations(self, user_id, novel_title, limit=10):
        """Get hybrid recommendations - PLACEHOLDER IMPLEMENTATION"""
        logger.info(
            f"Getting hybrid recommendations for user {user_id} and novel {novel_title} with limit {limit}"
        )
        recommendation = hybrid_recommendations(user_id, novel_title, limit)

        logger.info(f"Found hybrid recommendations: {recommendation}")
        return recommendation

    # Content-based recommendation
    def get_similar_novels(self, novel_title, limit=10):
        """Get content-based similar novels - PLACEHOLDER IMPLEMENTATION"""
        logger.info(f"Getting content-based recommendations for novel {novel_title}")
        recommendation = content_based_recommendations(novel_title, limit)
        logger.info(f"Found {len(recommendation)} similar novels")
        return recommendation

    # Collaborative recommendation
    def get_user_recommendations(self, user_id, limit=10):
        """Get collaborative filtering recommendations for user - PLACEHOLDER IMPLEMENTATION"""
        logger.info(f"Getting collaborative recommendations for user {user_id}")
        recommendation = collaborative_recommendations(user_id, limit)
        return recommendation

    def get_cache_stats(self):
        """Get cache statistics"""
        if not self.redis:
            return {"status": "Redis not available"}

        try:
            info = self.redis.info()
            # Get key count for current database
            db_info = info.get(f"db{self.redis_db}", {})
            key_count = db_info.get("keys", 0)

            stats = {
                "hits": info.get("keyspace_hits", 0),
                "misses": info.get("keyspace_misses", 0),
                "keys": key_count,
                "memory_used": info.get("used_memory_human", "unknown"),
                "uptime_seconds": info.get("uptime_in_seconds", 0),
            }
            return stats
        except Exception as e:
            logger.error(f"Error getting Redis stats: {e}")
            return {"status": f"Error: {str(e)}"}

    def clear_cache(self):
        """Clear all cached recommendations"""
        if not self.redis:
            return False

        try:
            # Only clear keys in our database, not the entire Redis instance
            self.redis.flushdb()
            logger.info("Cache cleared successfully")
            return True
        except Exception as e:
            logger.error(f"Error clearing cache: {e}")
            return False

    def invalidate_user_cache(self, user_id):
        """Invalidate cache for a specific user"""
        if not self.redis or not user_id:
            return

        try:
            # Find and delete all keys related to this user
            pattern = f"*{user_id}*"
            keys = list(self.redis.scan_iter(match=pattern))
            if keys:
                self.redis.delete(*keys)
                logger.info(f"Invalidated {len(keys)} cache entries for user {user_id}")
        except Exception as e:
            logger.error(f"Error invalidating user cache: {e}")

    def invalidate_novel_cache(self, novel_title):
        """Invalidate cache for a specific novel"""
        if not self.redis or not novel_title:
            return

        try:
            # Find and delete all keys related to this novel
            pattern = f"*{novel_title}*"
            keys = list(self.redis.scan_iter(match=pattern))
            if keys:
                self.redis.delete(*keys)
                logger.info(
                    f"Invalidated {len(keys)} cache entries for novel {novel_title}"
                )
        except Exception as e:
            logger.error(f"Error invalidating novel cache: {e}")


if __name__ == "__main__":
    service = RecommendationService()
    service.start()
