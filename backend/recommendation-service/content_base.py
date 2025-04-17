import pandas as pd
import numpy as np
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics.pairwise import cosine_similarity
import re
import pickle
import os

# Function to create and save the recommendation model
def create_recommendation_model(data_path='all_novels_info.csv', model_dir='recommendation_model'):
    """
    Create and save recommendation model components for future use
    
    Args:
        data_path (str): Path to the CSV file with novel data
        model_dir (str): Directory to save model files
    """
    # Create model directory if it doesn't exist
    if not os.path.exists(model_dir):
        os.makedirs(model_dir)
    
    print("Loading data...")
    data = pd.read_csv(data_path)
    print(f"Loaded {len(data)} novels")
    
    # Fill missing values
    data['description'] = data['description'].fillna('')
    data['genre'] = data['genre'].fillna('')
    data['author'] = data['author'].fillna('Unknown Author')
    data['translator'] = data['translator'].fillna('')
    
    # Convert rating to numeric
    data['rating'] = pd.to_numeric(data['rating'], errors='coerce')
    data['rating_count'] = pd.to_numeric(data['rating_count'], errors='coerce')
    
    # Create a combined features text for TF-IDF
    def create_soup(x):
        # Combine the most important text features with weights
        genre = str(x['genre']) + ' ' + str(x['genre']) + ' ' + str(x['genre'])
        author = str(x['author']) + ' ' + str(x['author'])
        title = str(x['title']) + ' ' + str(x['title'])
        translator = str(x['translator'])
        description = str(x['description'])
        
        return f"{genre} {author} {title} {translator} {description}"
    
    print("\nCreating combined features...")
    data['soup'] = data.apply(create_soup, axis=1)
    
    # Create TF-IDF matrix
    print("Creating TF-IDF vectors...")
    tfidf = TfidfVectorizer(stop_words='english', max_features=5000)
    tfidf_matrix = tfidf.fit_transform(data['soup'])
    print(f"TF-IDF matrix shape: {tfidf_matrix.shape}")
    
    # Compute cosine similarity matrix
    print("Computing similarity matrix...")
    cosine_sim = cosine_similarity(tfidf_matrix, tfidf_matrix)
    print(f"Similarity matrix shape: {cosine_sim.shape}")
    
    # Create a reverse map of indices and titles
    indices = pd.Series(data.index, index=data['title']).drop_duplicates()
    
    # Save all components
    print(f"Saving model components to {model_dir}...")
    
    # Save processed dataframe
    data.to_pickle(os.path.join(model_dir, 'processed_data.pkl'))
    
    # Save TF-IDF vectorizer
    with open(os.path.join(model_dir, 'tfidf_vectorizer.pkl'), 'wb') as f:
        pickle.dump(tfidf, f)
    
    # Save similarity matrix (can be large)
    np.save(os.path.join(model_dir, 'cosine_sim_matrix.npy'), cosine_sim)
    
    # Save indices mapping
    indices.to_pickle(os.path.join(model_dir, 'indices_mapping.pkl'))
    
    print("Model components saved successfully!")
    
    return data, tfidf, cosine_sim, indices

# Function to load the saved recommendation model
def load_recommendation_model(model_dir='recommendation_model'):
    """
    Load pre-computed recommendation model components
    
    Args:
        model_dir (str): Directory where model files are saved
        
    Returns:
        tuple: (data, tfidf_vectorizer, cosine_sim, indices)
    """
    print(f"Loading recommendation model from {model_dir}...")
    
    if not os.path.exists(model_dir):
        print(f"Model directory {model_dir} not found. Creating new model...")
        return create_recommendation_model()
    
    try:
        # Load processed dataframe
        data = pd.read_pickle(os.path.join(model_dir, 'processed_data.pkl'))
        
        # Load TF-IDF vectorizer
        with open(os.path.join(model_dir, 'tfidf_vectorizer.pkl'), 'rb') as f:
            tfidf = pickle.load(f)
        
        # Load similarity matrix
        cosine_sim = np.load(os.path.join(model_dir, 'cosine_sim_matrix.npy'))
        
        # Load indices mapping
        indices = pd.read_pickle(os.path.join(model_dir, 'indices_mapping.pkl'))
        
        print("Model components loaded successfully!")
        print(f"Loaded {len(data)} novels")
        return data, tfidf, cosine_sim, indices
        
    except Exception as e:
        print(f"Error loading model components: {e}")
        print("Creating new model...")
        return create_recommendation_model()

# Function to get recommendations (same as before)
def get_recommendations(title, cosine_sim, data, indices, top_n=10):
    """
    Get top N movie recommendations based on content similarity
    """
    try:
        # Get the index of the novel with matching title
        idx = indices[title]
    except KeyError:
        print(f"Novel '{title}' not found in database")
        # Find closest match
        closest_match = data['title'].str.contains(title, case=False, regex=False)
        if closest_match.any():
            closest_title = data.loc[closest_match, 'title'].iloc[0]
            print(f"Using closest match: '{closest_title}'")
            idx = indices[closest_title]
        else:
            return pd.DataFrame()
            
    # Get similarity scores for all novels with the target novel
    sim_scores = list(enumerate(cosine_sim[idx]))
    
    # Sort novels based on similarity scores
    sim_scores = sorted(sim_scores, key=lambda x: x[1], reverse=True)
    
    # Get top N most similar novels (skip the first as it's the input novel)
    sim_scores = sim_scores[1:top_n+1]
    
    # Get novel indices
    novel_indices = [i[0] for i in sim_scores]
    similarity_scores = [i[1] for i in sim_scores]
    
    print(f"data {data.iloc[novel_indices]}")
    
    # Create DataFrame with recommendations
    recommendations = data.iloc[novel_indices][['novel_id', 'title']].copy()
    recommendations['similarity'] = similarity_scores

    print(f"Found {recommendations}")
    
    return recommendations

# Main function
def main():
    model_dir = 'recommendation_model'
    
    # Check if model exists and load it, or create a new one
    if os.path.exists(model_dir) and all(os.path.exists(os.path.join(model_dir, f)) 
                                         for f in ['processed_data.pkl', 'cosine_sim_matrix.npy']):
        data, tfidf, cosine_sim, indices = load_recommendation_model(model_dir)
    else:
        data, tfidf, cosine_sim, indices = create_recommendation_model(model_dir=model_dir)
    
    # Test the recommendation system
    print("\n=== CONTENT-BASED RECOMMENDATION SYSTEM ===")
    test_title = data['title'].iloc[0]  # Use the first novel as a test
    print(f"\nFinding recommendations similar to: '{test_title}'")
    recommendations = get_recommendations(test_title, cosine_sim, data, indices)
    
    # Display recommendations
    if not recommendations.empty:
        print(f"\nTop 10 recommendations for '{test_title}':")
        for i, (_, row) in enumerate(recommendations.iterrows(), 1):
            # print(f"{i}. {row['title']} by {row['author']}")
            # print(f"   Genre: {row['genre']}")
            print(f"   Similarity: {row['similarity']:.2f}")
            # print(f"   Rating: {row['rating']}")
            print()
    
    # Interactive mode
    print("\nEntering interactive mode...")
    while True:
        query = input("\nEnter a novel title (or 'quit' to exit): ")
        if query.lower() == 'quit':
            break
            
        recommendations = get_recommendations(query, cosine_sim, data, indices)
        if not recommendations.empty:
            print(f"\nTop 10 recommendations for '{query}':")
            for i, (_, row) in enumerate(recommendations.iterrows(), 1):
                # print(f"{i}. {row['title']} by {row['author']}")
                # print(f"   Genre: {row['genre']}")
                print(f"   Similarity: {row['similarity']:.2f}")
                # print(f"   Rating: {row['rating']}")
                print()

if __name__ == "__main__":
    main()