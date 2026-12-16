""" 训练任务优先级分类器。特征顺序：标题长度、描述长度、紧急关键词、小时。"""
import numpy as np
import pandas as pd
import joblib
from sklearn.ensemble import RandomForestClassifier

rng = np.random.default_rng(42)
n = 800
title_len = rng.integers(5, 80, n)
desc_len = rng.integers(0, 500, n)
urgent_kw = rng.integers(0, 2, n)
hour = rng.integers(0, 24, n)

# 规则：含紧急词、描述长、工作时段 -> 优先级更高
score = urgent_kw * 3 + (desc_len > 250).astype(int) + ((hour >= 9) & (hour <= 18)).astype(int)
priority = np.where(score >= 3, "HIGH", np.where(score >= 2, "MEDIUM", "LOW"))

X = pd.DataFrame({
    "title_len": title_len,
    "desc_len": desc_len,
    "urgent_kw": urgent_kw,
    "hour": hour,
})
clf = RandomForestClassifier(n_estimators=100, random_state=42)
clf.fit(X, priority)
joblib.dump(clf, "priority_model.joblib")

from sklearn.model_selection import train_test_split
Xtr, Xte, ytr, yte = train_test_split(X, priority, test_size=0.2, random_state=42)
clf2 = RandomForestClassifier(n_estimators=100, random_state=42).fit(Xtr, ytr)
print(" 模型已保存: priority_model.joblib")
print(" 验证准确率:", round(clf2.score(Xte, yte), 3))