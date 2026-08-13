package com.nexovra.dto;

public class AnomalyPredictionResponse {
    private Boolean isAnomaly;
    private Double anomalyScore;
    private Double confidence;
    
    // Constructors
    public AnomalyPredictionResponse() {}
    
    public AnomalyPredictionResponse(Boolean isAnomaly, Double anomalyScore, Double confidence) {
        this.isAnomaly = isAnomaly;
        this.anomalyScore = anomalyScore;
        this.confidence = confidence;
    }
    
    // Getters and Setters
    public Boolean getIsAnomaly() { return isAnomaly; }
    public void setIsAnomaly(Boolean anomaly) { isAnomaly = anomaly; }
    
    public Double getAnomalyScore() { return anomalyScore; }
    public void setAnomalyScore(Double anomalyScore) { this.anomalyScore = anomalyScore; }
    
    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }
}