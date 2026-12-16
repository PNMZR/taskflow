"""FastAPI 推理服务：为 Spring Boot 提供任务优先级预测。"""
import joblib
import pandas as pd
from fastapi import FastAPI
from pydantic import BaseModel

model = joblib.load("priority_model.joblib")
app = FastAPI(title="TaskFlow Priority ML Service", version="1.0")


class PredictRequest(BaseModel):
    title_len: int
    desc_len: int
    urgent_kw: int
    hour: int


class PredictResponse(BaseModel):
    priority: str
    code: int
    confidence: float


@app.get("/health")
def health():
    return {"status": "UP", "model": "priority_model.joblib"}


@app.post("/predict", response_model=PredictResponse)
def predict(req: PredictRequest):
    X = pd.DataFrame([{
        "title_len": req.title_len,
        "desc_len": req.desc_len,
        "urgent_kw": req.urgent_kw,
        "hour": req.hour,
    }])
    pred = model.predict(X)[0]
    proba = model.predict_proba(X).max()
    code = {"LOW": 0, "MEDIUM": 1, "HIGH": 2}[pred]
    return PredictResponse(priority=pred, code=code, confidence=round(float(proba), 4))