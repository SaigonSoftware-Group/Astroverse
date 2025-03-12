import json
import os
import time
import logging
from kafka import KafkaConsumer, KafkaProducer
import numpy as np
import threading
import signal
import sys
from hybrid import hybrid_recommendations, content_based_recommendations, collaborative_recommendations

# Setup logging
logging.basicConfig(
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s',
    level=logging.INFO
)
logger = logging.getLogger('recommendation-service')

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
        self.bootstrap_servers = os.getenv('KAFKA_BOOTSTRAP_SERVERS', 'localhost:9092')
        self.request_topic = os.getenv('REQUEST_TOPIC', 'recommendation-requests')
        self.response_topic = os.getenv('RESPONSE_TOPIC', 'recommendation-responses')
        self.group_id = os.getenv('GROUP_ID', 'recommendation-service-group')
        self.health_port = int(os.getenv('HEALTH_CHECK_PORT', '8085'))
        
        logger.info("Initializing recommendation models...")
        try:
            # Placeholder for actual model initialization
            # In a real implementation, you would load your ML models here
            logger.info("Models initialized successfully")
        except Exception as e:
            logger.error(f"Error initializing models: {e}", exc_info=True)
        
        # Initialize Kafka producer
        try:
            self.producer = KafkaProducer(
                bootstrap_servers=self.bootstrap_servers,
                value_serializer=lambda v: json.dumps(v, cls=NumpyEncoder).encode('utf-8')
            )
            logger.info(f"Kafka producer connected to {self.bootstrap_servers}")
        except Exception as e:
            logger.error(f"Failed to initialize Kafka producer: {e}", exc_info=True)
            self.producer = None
        
        # Initialize Kafka consumer
        try:
            self.consumer = KafkaConsumer(
                self.request_topic,
                bootstrap_servers=self.bootstrap_servers,
                auto_offset_reset='latest',
                enable_auto_commit=True,
                group_id=self.group_id,
                value_deserializer=lambda x: json.loads(x.decode('utf-8')),
                max_poll_interval_ms=300000  # 5 minutes
            )
            logger.info(f"Kafka consumer connected to {self.bootstrap_servers}, listening on {self.request_topic}")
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
    
    def start_health_server(self):
        """Start a simple HTTP server for health checks"""
        from http.server import HTTPServer, BaseHTTPRequestHandler
        import threading
        
        class HealthHandler(BaseHTTPRequestHandler):
            def do_GET(self):
                if self.path == "/health":
                    self.send_response(200)
                    self.send_header('Content-type', 'application/json')
                    self.end_headers()
                    self.wfile.write(json.dumps({
                        "status": "UP",
                        "timestamp": time.time()
                    }).encode())
                else:
                    self.send_response(404)
                    self.end_headers()
                    
            def log_message(self, format, *args):
                # Suppress logs for health checks to avoid cluttering
                pass
        
        def run_server():
            try:
                server = HTTPServer(('0.0.0.0', self.health_port), HealthHandler)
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
                    if request_data.get("user_id") is not None:
                        user_id = int(request_data.get("user_id"))
                    else: # Default to user ID 1
                        user_id = None
                    novel_title = request_data.get("novel_title")
                    limit = request_data.get("limit", 10)
                    
                    # Process different types of recommendation requests
                    if request_type == "similar-novels":
                        recommendations = self.get_similar_novels(novel_title, limit)
                    elif request_type == "user-based":
                        recommendations = self.get_user_recommendations(user_id, limit)
                    else:
                        # Default hybrid approach
                        recommendations = self.get_hybrid_recommendations(user_id, novel_title, limit)
                    
                    # Send response back
                    response = {
                        "request_id": request_id,
                        "recommendations": recommendations,
                        "timestamp": int(time.time())
                    }
                    
                    if self.producer:
                        self.producer.send(
                            self.response_topic, 
                            key=str(request_id).encode('utf-8') if request_id else None, 
                            value=response
                        )
                        logger.info(f"Sent recommendations for request {request_id}, found {len(recommendations)} items")
                    else:
                        logger.error("Kafka producer not available. Cannot send response.")
                    
                except Exception as e:
                    logger.error(f"Error processing request: {e}", exc_info=True)
                    # Send error response if possible
                    if 'request_id' in locals() and self.producer:
                        error_response = {
                            "request_id": request_id,
                            "error": str(e),
                            "timestamp": int(time.time())
                        }
                        self.producer.send(self.response_topic, value=error_response)
        except Exception as e:
            if self.running:  # Only log if not in shutdown
                logger.error(f"Consumer thread error: {e}", exc_info=True)

    
    def get_hybrid_recommendations(self, user_id, novel_title, limit=10):
        """Get hybrid recommendations - PLACEHOLDER IMPLEMENTATION"""
        logger.info(f"Getting hybrid recommendations for user {user_id} and novel {novel_title}")
        recommendation = hybrid_recommendations(user_id, novel_title)
        return recommendation
    
    #Content-based recommendation
    def get_similar_novels(self, novel_title, limit=10):
        """Get content-based similar novels - PLACEHOLDER IMPLEMENTATION"""
        logger.info(f"Getting content-based recommendations for novel {novel_title}")
        recommendation = content_based_recommendations(novel_title, limit)
        logger.info(f"Found {len(recommendation)} similar novels")
        # This is just a placeholder implementation with correct field names to match Java DTO
        return recommendation
    
    #Collaborative recommendation
    def get_user_recommendations(self, user_id, limit=10):
        """Get collaborative filtering recommendations for user - PLACEHOLDER IMPLEMENTATION"""
        logger.info(f"Getting collaborative recommendations for user {user_id}")
        # This is just a placeholder implementation with correct field names to match Java DTO
        recommendation = collaborative_recommendations(user_id, limit)
        return recommendation


if __name__ == "__main__":
    service = RecommendationService()
    service.start()