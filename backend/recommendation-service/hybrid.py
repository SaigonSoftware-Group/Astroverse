import pandas as pd
import numpy as np
from sklearn.metrics.pairwise import cosine_similarity
from collaborative import load_collaborative_model, recommend_novels
from content_base import load_recommendation_model, get_recommendations

    # Load models
data, ratings_df, predicted_ratings, novel_mapping = load_collaborative_model('collaborative_model')
content_data, tfidf, cosine_sim, indices = load_recommendation_model('recommendation_model')
def hybrid_recommendations(user_id, novel_title, collaborative_model_dir='collaborative_model', content_model_dir='recommendation_model', n=10):
    """
    Generate hybrid recommendations based on both collaborative and content-based filtering.

    Args:
        user_id (int): User ID for collaborative filtering.
        novel_title (str): Title of the novel for content-based filtering.
        collaborative_model_dir (str): Directory for the collaborative model.
        content_model_dir (str): Directory for the content-based model.
        n (int): Number of recommendations to return.

    Returns:
        DataFrame: Top n recommended novels.
    """

    # Get collaborative recommendations
    collaborative_recs = recommend_novels(user_id, predicted_ratings, novel_mapping, n)


    # Get content-based recommendations
    content_recs = get_recommendations(novel_title, cosine_sim, content_data, indices, n)

    # Combine recommendations
    combined_recs = pd.concat([collaborative_recs, content_recs]).drop_duplicates(subset='title')
    
    # Rank by predicted rating or similarity
    combined_recs = combined_recs.sort_values(by='predicted_rating', ascending=False).head(n)

    combined_recs.index.name = 'novelId'
    
    print("Combined Recommendations:" , combined_recs)
    
    combined_recs = combined_recs[['novel_id_str','title','rating', 'predicted_rating']]
    
    formatted_recs = []
    for _, row in combined_recs.iterrows():
        formatted_recs.append({
            "novelId": row['novel_id_str'],
            "title": row['title'],
            "score": float(row['predicted_rating'])
        })
        
    print("Formatted Recommendations:" , formatted_recs)
    return formatted_recs

def content_based_recommendations(novel_title, n=10):
    """
    Get content-based recommendations for a given novel title.

    Args:
        novel_title (str): Title of the novel.
        n (int): Number of recommendations to return.
    """
    content_recs = get_recommendations(novel_title, cosine_sim, content_data, indices, n)
    content_recs.index.name = 'novelId'
    formatted_recs = []
    for _, row in content_recs.iterrows():
        formatted_recs.append({
            "novelId": str(row.name),
            "title": row['title'],
            "score": float(row['similarity'])
        })
    return formatted_recs

def collaborative_recommendations(user_id, n=10):
    """
    Get collaborative recommendations for a given user ID.

    Args:
        user_id (int): User ID.
        n (int): Number of recommendations to return.
    """
    # Get collaborative recommendations
    collaborative_recs = recommend_novels(user_id, predicted_ratings, novel_mapping, n)
    collaborative_recs.index.name = 'novelId'
    formatted_recs = []
    for _, row in collaborative_recs.iterrows():
        formatted_recs.append({
            "novelId": str(row.name),
            "title": row['title'],
            "score": float(row['predicted_rating'])
        })
    return formatted_recs

def evaluate_hybrid_model(user_id, novel_title, collaborative_model_dir='collaborative_model', content_model_dir='recommendation_model'):
    """
    Evaluate the hybrid recommendation model.

    Args:
        user_id (int): User ID for collaborative filtering.
        novel_title (str): Title of the novel for content-based filtering.
        collaborative_model_dir (str): Directory for the collaborative model.
        content_model_dir (str): Directory for the content-based model.

    Returns:
        None
    """
    # Load models
    data, ratings_df, predicted_ratings, novel_mapping = load_collaborative_model(collaborative_model_dir)
    content_data, tfidf, cosine_sim, indices = load_recommendation_model(content_model_dir)

    # Get recommendations
    recommendations = hybrid_recommendations(user_id, novel_title, collaborative_model_dir, content_model_dir)

    # Evaluate recommendations (implement evaluation metrics as needed)
    print("Evaluating hybrid model...")
    # Example evaluation metrics can be added here

if __name__ == "__main__":
    # Example usage
    user_id = 42  # Example user ID
    novel_title = "Cây Nấm Nhỏ"  # Example novel title
    recommendations = hybrid_recommendations(user_id, novel_title)
    # print(recommendations.iloc)