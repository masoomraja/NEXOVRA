import pickle
import os
import numpy as np
from sklearn.ensemble import IsolationForest

MODEL_PATH = os.path.join(os.path.dirname(__file__), "isolation_forest.pkl")

def train_and_save_model():
    """
    Generates synthetic system metric training data to fit the Isolation Forest.
    Saves the trained model as a pickle file.
    """
    np.random.seed(42)
    
    # Generate 1000 normal records (e.g. low-to-medium CPU, low error rate, etc.)
    normal_data = []
    for _ in range(1000):
        sample = [
            np.random.uniform(0.2, 0.6),   # cpu_usage (20-60%)
            np.random.uniform(0.3, 0.7),   # memory_usage (30-70%)
            np.random.uniform(0.4, 0.7),   # disk_usage (40-70%)
            np.random.uniform(0.1, 0.5),   # request_count (1000-5000 requests scaled)
            np.random.uniform(0.02, 0.15),  # response_time (100-750ms scaled)
            np.random.uniform(0.01, 0.05),  # error_rate (1-5%)
            np.random.uniform(0.1, 0.5)    # active_users (500-2500 scaled)
        ]
        normal_data.append(sample)
        
    # Generate 50 anomalies (extreme spikes in CPU, memory, error rates, response times)
    anomaly_data = []
    for _ in range(50):
        sample = [
            np.random.uniform(0.8, 1.0),   # spikes
            np.random.uniform(0.8, 1.0),
            np.random.uniform(0.7, 0.9),
            np.random.uniform(0.6, 1.0),
            np.random.uniform(0.6, 1.0),
            np.random.uniform(0.4, 0.9),   # high error rate
            np.random.uniform(0.7, 1.0)
        ]
        anomaly_data.append(sample)
        
    X_train = np.vstack([normal_data, anomaly_data])
    
    # Train the Isolation Forest
    # Contamination defines the expected ratio of outliers in training data (5%)
    model = IsolationForest(contamination=0.05, random_state=42)
    model.fit(X_train)
    
    # Save the trained model
    with open(MODEL_PATH, "wb") as f:
        pickle.dump(model, f)
        
    print(f"Model trained and saved to {MODEL_PATH}")
    return model

def load_model() -> IsolationForest:
    """
    Loads the trained model or triggers training if model doesn't exist.
    """
    if not os.path.exists(MODEL_PATH):
        return train_and_save_model()
    
    with open(MODEL_PATH, "rb") as f:
        return pickle.load(f)

# Load/Initialize the model at module load time
_model = load_model()

def predict(X: np.ndarray):
    """
    Predicts if a sample is an anomaly.
    Returns: (is_anomaly, scaled_score, confidence)
    """
    # model.predict returns 1 for inliers (normal) and -1 for outliers (anomalies)
    prediction = _model.predict(X)[0]
    is_anomaly = bool(prediction == -1)
    
    # decision_function returns values where lower values indicate anomalies (typically in [-0.5, 0.5])
    raw_score = _model.decision_function(X)[0]
    
    # Scale score to fit the range [-1.0, 1.0] expected by Spring Boot
    # This aligns scikit-learn decision scores with the java severity thresholds
    if is_anomaly:
        # Map raw_score in [-0.5, 0.0] to [-1.0, 0.0)
        score = max(-1.0, raw_score * 2.0)
    else:
        # Map raw_score in [0.0, 0.5] to [0.0, 1.0]
        score = min(1.0, raw_score * 2.0)
        
    # Heuristic confidence based on the absolute distance from decision boundary
    confidence = float(min(1.0, abs(raw_score) / 0.25))
    
    return is_anomaly, float(score), confidence
