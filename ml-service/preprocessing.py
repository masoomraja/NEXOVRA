import numpy as np
from typing import Dict

# The exact features the Java preprocessor outputs and the Isolation Forest model uses
FEATURE_ORDER = [
    "cpu_usage",
    "memory_usage",
    "disk_usage",
    "request_count",
    "response_time",
    "error_rate",
    "active_users"
]

def preprocess_features(features: Dict[str, float]) -> np.ndarray:
    """
    Extracts features in the defined order. Default missing features to 0.0.
    Returns a 2D numpy array ready for Isolation Forest.
    """
    vector = [features.get(feature, 0.0) for feature in FEATURE_ORDER]
    return np.array([vector])
