import pandas as pd
import numpy as np
from sklearn.metrics.pairwise import cosine_similarity
from scipy.sparse.linalg import svds
import pickle
import os

def create_collaborative_model(data_path='all_novels_info.csv', model_dir='collaborative_model'):
    """
    Create a collaborative filtering model based on ratings
    
    Args:
        data_path (str): Path to CSV with novel data
        model_dir (str): Directory to save model files
    """
    # Create model directory if it doesn't exist
    if not os.path.exists(model_dir):
        os.makedirs(model_dir)
    
    print("Loading data...")
    data = pd.read_csv(data_path)
    print(f"Loaded {len(data)} novels")
    
    # Convert rating to numeric
    data['rating'] = pd.to_numeric(data['rating'], errors='coerce').fillna(0)
    data['rating_count'] = pd.to_numeric(data['rating_count'], errors='coerce').fillna(0)
    
    # Create a rating matrix (we'll simulate users based on rating distribution)
    # The more ratings a novel has, the more users have rated it
    print("\nGenerating synthetic user ratings...")
    
    # Create a simple user-item matrix with synthetic users
    # Let's create a utility matrix with 1000 synthetic users
    num_novels = len(data)
    num_users = 10000
    
    # Initialize rating matrix with zeros
    ratings_matrix = np.zeros((num_users, num_novels))
    
    # For each novel, assign ratings to a number of users proportional to its rating_count
    np.random.seed(42)  # For reproducibility
    
    for item_idx in range(num_novels):
        novel = data.iloc[item_idx]
        # Calculate how many users should rate this novel based on rating_count
        # Normalize to our synthetic user count
        if novel['rating_count'] > 0:
            # Scale down the actual rating count to fit our synthetic user count
            # The magic number 50 is just a scaling factor - adjust based on your data
            num_ratings = min(int(novel['rating_count'] / 50) + 1, num_users)
            
            # Randomly select users who will rate this novel
            user_indices = np.random.choice(num_users, num_ratings, replace=False)
            
            # Generate ratings around the novel's average rating with some noise
            avg_rating = novel['rating']
            if avg_rating > 0:
                # Add noise to ratings (centered around the average with standard deviation of 0.5)
                user_ratings = np.random.normal(avg_rating, 0.5, num_ratings)
                # Clip ratings to be between 1 and 5
                user_ratings = np.clip(user_ratings, 1, 5)
                
                # Assign these ratings to the selected users
                ratings_matrix[user_indices, item_idx] = user_ratings
    
    print(f"Created synthetic ratings matrix with shape {ratings_matrix.shape}")
    
    # Create user and novel ID mappings
    user_ids = np.arange(num_users)
    novel_ids = data['title'].values
    
    # Convert to a DataFrame for easier manipulation
    ratings_df = pd.DataFrame({
        'user_id': np.repeat(user_ids, num_novels),
        'novel_id': np.tile(data['novel_id'].str.extract(r'(\d+)').astype(int).values.flatten(), num_users),
        'rating': ratings_matrix.flatten()
    })

    print(data['novel_id'].str.extract(r'(\d+)').astype(int).values.flatten())
    # Remove zero ratings
    ratings_df = ratings_df[ratings_df['rating'] > 0]
    print(f"Created ratings dataframe with {len(ratings_df)} non-zero ratings")
    
    print(f"RatingDf shape: {ratings_df}")
    
    duplicates = ratings_df[ratings_df.duplicated(subset=['user_id', 'novel_id'], keep=False)]
    print(f"Found {len(duplicates)} duplicate entries in ratings_df:")
    print(duplicates)
    
    ratings_df = ratings_df.groupby(['user_id', 'novel_id'], as_index=False)['rating'].mean()
    
    print(f"Number of unique user-novel pairs: {len(ratings_df)}")
    
    # Create user-item matrix for SVD
    utility_matrix = ratings_df.pivot(index='user_id', columns='novel_id', values='rating').fillna(0)
    
    print(f"\nUtility matrix shape: {utility_matrix.shape}")
    
    # Fix the error in the SVD part of create_collaborative_model()
    print("\nPerforming SVD...")
    # Normalize by subtracting mean rating for each user
    utility_matrix_mean = np.mean(utility_matrix, axis=1)
    # Convert Series to numpy array before reshaping
    utility_matrix_mean_np = utility_matrix_mean.to_numpy()
    utility_matrix_demeaned = utility_matrix.values - utility_matrix_mean_np.reshape(-1, 1)
    
    print(f"Utility matrix:", utility_matrix)
    
    print(f"Utility matrix shape:", utility_matrix_demeaned.shape)
    
    # SVD decomposition
    num_users, num_novels = utility_matrix_demeaned.shape
    k = min(50, num_users, num_novels)  # Đảm bảo k không vượt quá kích thước nhỏ nhất
    if k <= 0:
        raise ValueError("The value of k must be greater than 0.")
    print(f"Performing SVD with k={k}...")
    
    U, sigma, Vt = svds(utility_matrix_demeaned, k=k-1)  # Use 50 latent factors
    
    # Convert sigma to diagonal matrix
    sigma_diag = np.diag(sigma)
    
    # Reconstruct the prediction matrix
    # Again use the numpy array version for reshaping
    predicted_ratings = np.dot(np.dot(U, sigma_diag), Vt) + utility_matrix_mean_np.reshape(-1, 1)
    print(f"Created prediction matrix with shape {predicted_ratings.shape}")
    
    utility_matrix.index = np.arange(num_users)  # Đặt index là user_id
    print(f"Utility matrix index: {utility_matrix.index}")
    # Convert back to DataFrame
    predicted_df = pd.DataFrame(predicted_ratings, 
                              index=utility_matrix.index, 
                              columns=utility_matrix.columns)
    
    # Save model components
    print(f"\nSaving collaborative model to {model_dir}...")
    
    # Save original data
    data.to_pickle(os.path.join(model_dir, 'novels_data.pkl'))
    
    # Save ratings data
    ratings_df.to_pickle(os.path.join(model_dir, 'ratings_df.pkl'))
    
    # Save utility matrix
    utility_matrix.to_pickle(os.path.join(model_dir, 'utility_matrix.pkl'))
    
    # Save prediction matrix
    predicted_df.to_pickle(os.path.join(model_dir, 'predicted_ratings.pkl'))
    
    
    # Save novel ID mapping
    novel_mapping = pd.DataFrame({
        'novel_id_str': data['novel_id'].values,
        'title': data['title'].values,
        'author': data['author'].values,
        'genre': data['genre'].values,
        'rating': data['rating'].values
    })

    # Extract numeric part from novel_id
    novel_mapping['novel_id'] = novel_mapping['novel_id_str'].str.extract(r'(\d+)').astype(int)

    print(f"Novel mapping: {novel_mapping}")

    # Save the mapping
    novel_mapping.to_pickle(os.path.join(model_dir, 'novel_mapping.pkl'))
    
    print("Collaborative filtering model saved successfully!")
    
    return data, ratings_df, predicted_df, novel_mapping

def load_collaborative_model(model_dir='collaborative_model'):
    """
    Load pre-computed collaborative filtering model
    
    Args:
        model_dir (str): Directory where model files are saved
    """
    print(f"Loading collaborative model from {model_dir}...")
    
    if not os.path.exists(model_dir):
        print(f"Model directory not found. Creating new model...")
        return create_collaborative_model(model_dir=model_dir)
    
    try:
        # Load data
        data = pd.read_pickle(os.path.join(model_dir, 'novels_data.pkl'))
        ratings_df = pd.read_pickle(os.path.join(model_dir, 'ratings_df.pkl'))
        predicted_df = pd.read_pickle(os.path.join(model_dir, 'predicted_ratings.pkl'))
        novel_mapping = pd.read_pickle(os.path.join(model_dir, 'novel_mapping.pkl'))
        
        print("Collaborative model loaded successfully!")
        return data, ratings_df, predicted_df, novel_mapping
        
    except Exception as e:
        print(f"Error loading model: {e}")
        print("Creating new model...")
        return create_collaborative_model(model_dir=model_dir)

def recommend_novels(user_id, predicted_ratings, novel_mapping, limit=10):
    """
    Recommend novels for a user based on predicted ratings
    """
    index = user_id
    if user_id not in predicted_ratings.index:
        print("predicted_ratings.:" , predicted_ratings)
        print(f"User ID {user_id} not found in predicted_ratings.")
        index = predicted_ratings.index[0]  # Default to first user if not found

    # Get predicted ratings for this user
    user_ratings = predicted_ratings.loc[index]
    
    # Sort by rating
    top_recommendations = user_ratings.sort_values(ascending=False)
    
    # Get top n novel IDs
    top_novel_ids = top_recommendations.head(limit).index.tolist()
    
    # Ensure novel IDs are integers
    top_novel_ids = [int(novel_id) for novel_id in top_novel_ids]
    
    # Map back to novel information
    recommended_novels = novel_mapping[novel_mapping['novel_id'].isin(top_novel_ids)].copy()
    
    # Add predicted rating
    recommended_novels['predicted_rating'] = [top_recommendations[novel_id] for novel_id in recommended_novels['novel_id']]
    print("novel_mapping:", novel_mapping)
    recommended_novels['novel_id_str'] = novel_mapping['novel_id_str']
    
    # Sort by predicted rating
    recommended_novels = recommended_novels.sort_values('predicted_rating', ascending=False)

    return recommended_novels

def recommend_for_novel_readers(novel_title, data, predicted_ratings, novel_mapping, limit=10):
    """
    Recommend novels for users who like a particular novel
    
    Args:
        novel_title (str): Title of the novel
        data (DataFrame): DataFrame with novel data
        predicted_ratings (DataFrame): Matrix of predicted ratings
        novel_mapping (DataFrame): Mapping between novel IDs and metadata
        n (int): Number of recommendations to return
        
    Returns:
        DataFrame: Top n recommended novels
    """
    
    print("DN1 - Recommending novels for readers of a specific novel...")
    
    # Find the novel ID
    try:
        # First try exact match
        novel_row = novel_mapping[novel_mapping['title'] == novel_title]
        
        if novel_row.empty:
            # Try case-insensitive contains match
            novel_row = novel_mapping[novel_mapping['title'].str.contains(novel_title, case=False, na=False)]
            
            if novel_row.empty:
                # If still no match, find most similar title using string similarity
                from difflib import SequenceMatcher
                
                def similarity_ratio(a, b):
                    return SequenceMatcher(None, a.lower(), b.lower()).ratio()
                
                # Calculate similarity for all titles
                similarity_scores = novel_mapping['title'].apply(lambda x: similarity_ratio(novel_title, x))
                
                # Get the index of the most similar title
                best_match_idx = similarity_scores.idxmax()
                best_match_score = similarity_scores[best_match_idx]
                best_match_title = novel_mapping.loc[best_match_idx, 'title']
                
                if best_match_score > 0.5:  # Threshold for similarity
                    print(f"Novel '{novel_title}' not found. Using closest match: '{best_match_title}'")
                    novel_row = novel_mapping.iloc[[best_match_idx]]
                else:
                    print(f"Novel '{novel_title}' not found and no similar titles detected")
                    return pd.DataFrame()
            else:
                print(f"Using partial match: '{novel_row.iloc[0]['title']}'")
        
        novel_id = novel_row.iloc[0]['novel_id']
        
        # Find users who would rate this novel highly
        # Get users with highest predicted ratings for this novel
        user_ratings = predicted_ratings[novel_id].sort_values(ascending=False)
        top_users = user_ratings.head(10).index.tolist()
        
        # For these users, find other novels they would like
        # (excluding the input novel)
        all_recommendations = pd.DataFrame()
        
        for user_id in top_users:
            user_recs = recommend_novels(user_id, predicted_ratings, novel_mapping, n=20)
            # Remove the input novel if present
            user_recs = user_recs[user_recs['novel_id'] != novel_id]
            all_recommendations = pd.concat([all_recommendations, user_recs])
        
        # Count how many times each novel appears in recommendations
        novel_counts = all_recommendations['novel_id'].value_counts().reset_index()
        novel_counts.columns = ['novel_id', 'count']
        
        # Merge with novel information
        top_recommendations = novel_counts.merge(novel_mapping, on='novel_id')
        
        # Sort by count (frequency of recommendation) and then by average rating
        top_recommendations = top_recommendations.sort_values(['count', 'rating'], ascending=False)
        
        return top_recommendations.head(limit)
        
    except Exception as e:
        print(f"Error recommending for novel readers: {e}")
        import traceback
        traceback.print_exc()
        return pd.DataFrame()

# Main function
if __name__ == "__main__":
    # Create or load the collaborative filtering model
    data, ratings_df, predicted_ratings, novel_mapping = load_collaborative_model()
    
    print("\n=== COLLABORATIVE FILTERING RECOMMENDATION SYSTEM ===")
    
    # Example 1: Recommend for a specific user
    user_id = 199  # Example user ID
    print(f"\nTop recommendations for User {user_id}:")
    user_recommendations = recommend_novels(user_id, predicted_ratings, novel_mapping)
    
    for i, (_, row) in enumerate(user_recommendations.iterrows(), 1):
        print(f"{i}. {row['title']} by {row['author']}")
        print(f"   Genre: {row['genre']}")
        print(f"   Predicted Rating: {row['predicted_rating']:.2f}")
        print()
    
    # Example 2: Recommend for readers of a specific novel
    test_novel = data['title'].iloc[0]  # Use the first novel as example
    print(f"\nIf you liked '{test_novel}', you might also enjoy:")
    similar_recommendations = recommend_for_novel_readers(test_novel, data, predicted_ratings, novel_mapping)
    
    if not similar_recommendations.empty:
        for i, (_, row) in enumerate(similar_recommendations.iterrows(), 1):
            print(f"{i}. {row['title']} by {row['author']}")
            print(f"   Genre: {row['genre']}")
            print(f"   Rating: {row['rating']}")
            print(f"   Recommended by {row['count']} similar users")
            print()
    
    # Interactive mode
    print("\nEntering interactive mode...")
    while True:
        print("\nOptions:")
        print("1. Get recommendations for a user")
        print("2. Find novels similar to a specific novel")
        print("3. Exit")
        
        choice = input("Enter your choice (1-3): ")
        
        if choice == '1':
            try:
                user_id = int(input("Enter user ID (0-999): "))
                if 0 <= user_id < 1000:
                    recommendations = recommend_novels(user_id, predicted_ratings, novel_mapping)
                    print(f"\nTop recommendations for User {user_id}:")
                    for i, (_, row) in enumerate(recommendations.iterrows(), 1):
                        print(f"{i}. {row['title']} by {row['author']}")
                        print(f"   Predicted Rating: {row['predicted_rating']:.2f}")
                        print()
                else:
                    print("Invalid user ID. Please enter a number between 0 and 999.")
            except ValueError:
                print("Please enter a valid number.")
                
        elif choice == '2':
            novel_title = input("Enter a novel title: ")
            recommendations = recommend_for_novel_readers(novel_title, data, predicted_ratings, novel_mapping)
            if not recommendations.empty:
                print(f"\nIf you liked '{novel_title}', you might also enjoy:")
                for i, (_, row) in enumerate(recommendations.iterrows(), 1):
                    print(f"{i}. {row['title']} by {row['author']}")
                    print(f"   Recommended by {row['count']} similar users")
                    print()
            
        elif choice == '3':
            print("Exiting program.")
            break
            
        else:
            print("Invalid choice. Please enter 1, 2, or 3.")