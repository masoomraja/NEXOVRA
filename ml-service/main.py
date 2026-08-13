from fastapi import FastAPI, Response
from schemas import PredictionRequest, PredictionResponse
from preprocessing import preprocess_features
import model

app = FastAPI(
    title="NEXOVRA ML Service",
    description="FastAPI anomaly detection service utilizing Isolation Forest"
)

@app.post("/predict", response_model=PredictionResponse)
def predict_anomaly(request: PredictionRequest):
    """
    Receives system metrics, preprocesses them, passes them to Isolation Forest,
    and returns whether it is an anomaly, the scaled score, and the confidence score.
    """
    X = preprocess_features(request.features)
    is_anomaly, score, confidence = model.predict(X)
    
    return PredictionResponse(
        isAnomaly=is_anomaly,
        anomalyScore=score,
        confidence=confidence
    )

@app.get("/health")
def health():
    """
    Simple plain-text health check expected by Spring Boot client.
    """
    return Response(content="healthy", media_type="text/plain")
