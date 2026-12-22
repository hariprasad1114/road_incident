#!/usr/bin/env python3
"""
RoadSafe AI — Hybrid RF-RFE + Deep Learning (MLP) Training Pipeline
Zero-dependency Python 3.11 implementation for reproducible academic prototyping.

Pipeline:
1. Generate physics-inspired synthetic IoT accident sensor dataset (1,800 rows, 3 classes)
2. Audit missing values, stratified 80/20 train/test split, z-score scaling (fit on train only)
3. Random Forest (bootstrap trees + Gini impurity) inside Recursive Feature Elimination (RFE)
4. Train 3-layer Deep Neural Network (MLP: 6 -> 20 -> 12 -> 3, ReLU, Softmax, Adam) on selected features
5. Evaluate on held-out test set (accuracy, precision, recall, F1, confusion matrix)
6. Export trained model weights, scaler stats, RFE rankings, and honest metrics to Android assets
"""

import csv
import json
import math
import os
import random

SEED = 42
random.seed(SEED)

ALL_FEATURES = [
    "impact_intensity",
    "accel_magnitude",
    "vibration",
    "jerk_rate",
    "accel_x",
    "accel_y",
    "accel_z",
    "speed_kmh",
]
CLASSES = ["Minor", "Moderate", "Severe"]
TARGET_RFE_FEATURES = 6


def gauss(mu, sigma):
    return random.gauss(mu, sigma)


def clamp(v, lo, hi):
    return max(lo, min(hi, v))


def generate_dataset(csv_path, n_per_class=600):
    rows = []
    # Physics-informed distributions with realistic overlap between adjacent severity tiers
    specs = {
        0: {  # Minor
            "impact": (3.2, 0.9),
            "vib": (32.0, 10.5),
            "jerk": (24.0, 9.0),
            "speed": (30.0, 14.0),
            "ax": (-11.0, 4.0),
            "ay": (6.0, 4.5),
            "az": (9.8, 2.2),
        },
        1: {  # Moderate
            "impact": (6.3, 1.3),
            "vib": (60.0, 12.5),
            "jerk": (54.0, 14.0),
            "speed": (58.0, 16.0),
            "ax": (-22.0, 6.5),
            "ay": (12.0, 7.0),
            "az": (11.5, 4.0),
        },
        2: {  # Severe
            "impact": (10.6, 2.1),
            "vib": (86.0, 11.0),
            "jerk": (92.0, 20.0),
            "speed": (88.0, 19.0),
            "ax": (-37.0, 9.5),
            "ay": (19.0, 10.0),
            "az": (14.8, 6.0),
        },
    }

    for label, p in specs.items():
        for _ in range(n_per_class):
            ax = clamp(gauss(*p["ax"]), -60.0, 60.0)
            sign_y = -1.0 if random.random() < 0.5 else 1.0
            ay = clamp(sign_y * abs(gauss(*p["ay"])), -50.0, 50.0)
            az = clamp(gauss(*p["az"]), -35.0, 40.0)
            mag = math.sqrt(ax * ax + ay * ay + az * az)
            impact = clamp(gauss(*p["impact"]) + 0.08 * (mag - 20.0), 1.4, 20.0)
            vib = clamp(gauss(*p["vib"]) + 1.2 * (impact - 5.0), 5.0, 100.0)
            jerk = clamp(gauss(*p["jerk"]) + 2.1 * (impact - 5.0), 4.0, 160.0)
            speed = clamp(gauss(*p["speed"]), 5.0, 150.0)

            rows.append({
                "impact_intensity": round(impact, 3),
                "accel_magnitude": round(mag, 3),
                "vibration": round(vib, 3),
                "jerk_rate": round(jerk, 3),
                "accel_x": round(ax, 3),
                "accel_y": round(ay, 3),
                "accel_z": round(az, 3),
                "speed_kmh": round(speed, 3),
                "label": label,
                "severity": CLASSES[label],
            })

    random.shuffle(rows)
    os.makedirs(os.path.dirname(csv_path), exist_ok=True)
    with open(csv_path, "w", newline="") as f:
        writer = csv.DictWriter(f, fieldnames=ALL_FEATURES + ["label", "severity"])
        writer.writeheader()
        writer.writerows(rows)
    return rows


def stratified_split(rows, test_ratio=0.20):
    by_class = {0: [], 1: [], 2: []}
    for r in rows:
        by_class[r["label"]].append(r)
    train, test = [], []
    for c in [0, 1, 2]:
        items = by_class[c]
        random.shuffle(items)
        cut = int(len(items) * (1.0 - test_ratio))
        train.extend(items[:cut])
        test.extend(items[cut:])
    random.shuffle(train)
    random.shuffle(test)
    return train, test


def fit_scaler(rows, features):
    means = {}
    stds = {}
    n = len(rows)
    for feat in features:
        m = sum(r[feat] for r in rows) / n
        var = sum((r[feat] - m) ** 2 for r in rows) / max(1, n - 1)
        means[feat] = m
        stds[feat] = math.sqrt(var) if var > 1e-9 else 1.0
    return means, stds


def gini(counts):
    total = sum(counts)
    if total == 0:
        return 0.0
    return 1.0 - sum((c / total) ** 2 for c in counts)


class SimpleDecisionTree:
    def __init__(self, max_depth=5, min_samples=12, n_try=3):
        self.max_depth = max_depth
        self.min_samples = min_samples
        self.n_try = n_try
        self.importances = {}

    def fit(self, X, y, active_indices):
        self.importances = {idx: 0.0 for idx in active_indices}
        self.root = self._build(X, y, active_indices, 0)
        return self

    def _build(self, X, y, active_indices, depth):
        n = len(y)
        counts = [y.count(0), y.count(1), y.count(2)]
        parent_gini = gini(counts)
        if depth >= self.max_depth or n < self.min_samples or parent_gini == 0.0:
            return {"leaf": True, "pred": counts.index(max(counts))}

        k = min(len(active_indices), self.n_try)
        cand_feats = random.sample(active_indices, k)

        best_gain = 0.0
        best_feat = None
        best_thr = None
        best_left = None
        best_right = None

        for feat in cand_feats:
            vals = sorted(set(X[i][feat] for i in range(n)))
            if len(vals) < 2:
                continue
            step = max(1, len(vals) // 10)
            thresholds = [(vals[j] + vals[j + step]) * 0.5 for j in range(0, len(vals) - step, step)]
            for thr in thresholds:
                lc = [0, 0, 0]
                rc = [0, 0, 0]
                lidx = []
                ridx = []
                for i in range(n):
                    if X[i][feat] <= thr:
                        lc[y[i]] += 1
                        lidx.append(i)
                    else:
                        rc[y[i]] += 1
                        ridx.append(i)
                if not lidx or not ridx:
                    continue
                gain = parent_gini - (len(lidx) / n) * gini(lc) - (len(ridx) / n) * gini(rc)
                if gain > best_gain:
                    best_gain = gain
                    best_feat = feat
                    best_thr = thr
                    best_left = lidx
                    best_right = ridx

        if best_feat is None or best_gain <= 1e-6:
            return {"leaf": True, "pred": counts.index(max(counts))}

        self.importances[best_feat] += best_gain * n
        lX = [X[i] for i in best_left]
        ly = [y[i] for i in best_left]
        rX = [X[i] for i in best_right]
        ry = [y[i] for i in best_right]
        return {
            "leaf": False,
            "feat": best_feat,
            "thr": best_thr,
            "left": self._build(lX, ly, active_indices, depth + 1),
            "right": self._build(rX, ry, active_indices, depth + 1),
        }


def run_random_forest_rfe(train_rows, features, target_k=6, n_trees=15):
    X_all = [[r[f] for f in features] for r in train_rows]
    y_all = [r["label"] for r in train_rows]
    n = len(train_rows)

    active = list(range(len(features)))
    eliminated_order = []
    initial_importances = None
    final_importances = None

    while len(active) >= target_k:
        agg_imp = {idx: 0.0 for idx in active}
        n_try = max(2, int(math.sqrt(len(active))) + 1)
        for _ in range(n_trees):
            boot_idx = [random.randrange(n) for _ in range(n)]
            bX = [X_all[i] for i in boot_idx]
            by = [y_all[i] for i in boot_idx]
            tree = SimpleDecisionTree(max_depth=5, min_samples=16, n_try=n_try)
            tree.fit(bX, by, active)
            for idx, val in tree.importances.items():
                agg_imp[idx] += val

        total = sum(agg_imp.values()) or 1.0
        norm_imp = {idx: agg_imp[idx] / total for idx in active}

        if initial_importances is None:
            initial_importances = dict(norm_imp)

        if len(active) == target_k:
            final_importances = dict(norm_imp)
            break

        weakest = min(active, key=lambda idx: norm_imp[idx])
        eliminated_order.append((features[weakest], norm_imp[weakest]))
        active.remove(weakest)

    selected_ranked = sorted(active, key=lambda idx: -final_importances[idx])
    ranking_entries = []
    for rank, idx in enumerate(selected_ranked, start=1):
        ranking_entries.append({
            "feature": features[idx],
            "importance": round(final_importances[idx], 4),
            "initialImportance": round(initial_importances[idx], 4),
            "rfeRank": rank,
            "selected": True,
        })
    for offset, (feat_name, imp) in enumerate(reversed(eliminated_order), start=1):
        idx = features.index(feat_name)
        ranking_entries.append({
            "feature": feat_name,
            "importance": round(imp, 4),
            "initialImportance": round(initial_importances[idx], 4),
            "rfeRank": target_k + offset,
            "selected": False,
        })
    return [features[i] for i in selected_ranked], ranking_entries


def relu(x):
    return x if x > 0.0 else 0.0


def softmax(logits):
    m = max(logits)
    exps = [math.exp(z - m) for z in logits]
    s = sum(exps)
    return [e / s for e in exps]


def init_matrix(out_dim, in_dim):
    scale = math.sqrt(2.0 / in_dim)
    return [[gauss(0.0, scale) for _ in range(in_dim)] for _ in range(out_dim)]


class DeepMLP:
    """3-layer neural network: in_dim -> h1 -> h2 -> 3 with ReLU + Softmax + Adam."""

    def __init__(self, in_dim, h1=20, h2=12, out_dim=3):
        self.in_dim = in_dim
        self.h1 = h1
        self.h2 = h2
        self.out_dim = out_dim
        self.w1 = init_matrix(h1, in_dim)
        self.b1 = [0.0] * h1
        self.w2 = init_matrix(h2, h1)
        self.b2 = [0.0] * h2
        self.w3 = init_matrix(out_dim, h2)
        self.b3 = [0.0] * out_dim

    def forward(self, x):
        z1 = [sum(self.w1[i][j] * x[j] for j in range(self.in_dim)) + self.b1[i] for i in range(self.h1)]
        a1 = [relu(v) for v in z1]
        z2 = [sum(self.w2[i][j] * a1[j] for j in range(self.h1)) + self.b2[i] for i in range(self.h2)]
        a2 = [relu(v) for v in z2]
        z3 = [sum(self.w3[i][j] * a2[j] for j in range(self.h2)) + self.b3[i] for i in range(self.out_dim)]
        probs = softmax(z3)
        return z1, a1, z2, a2, probs

    def predict_probs(self, x):
        return self.forward(x)[4]

    def fit(self, X, y, epochs=90, lr=0.012, batch_size=32, l2=1e-4):
        n = len(X)
        # Adam states
        def zeros_mat(r, c):
            return [[0.0] * c for _ in range(r)]

        mw1, vw1 = zeros_mat(self.h1, self.in_dim), zeros_mat(self.h1, self.in_dim)
        mb1, vb1 = [0.0] * self.h1, [0.0] * self.h1
        mw2, vw2 = zeros_mat(self.h2, self.h1), zeros_mat(self.h2, self.h1)
        mb2, vb2 = [0.0] * self.h2, [0.0] * self.h2
        mw3, vw3 = zeros_mat(self.out_dim, self.h2), zeros_mat(self.out_dim, self.h2)
        mb3, vb3 = [0.0] * self.out_dim, [0.0] * self.out_dim

        b1_adam, b2_adam, eps = 0.9, 0.999, 1e-8
        step = 0
        indices = list(range(n))

        for epoch in range(epochs):
            random.shuffle(indices)
            for start in range(0, n, batch_size):
                batch = indices[start : start + batch_size]
                bs = len(batch)
                gw1, gb1 = zeros_mat(self.h1, self.in_dim), [0.0] * self.h1
                gw2, gb2 = zeros_mat(self.h2, self.h1), [0.0] * self.h2
                gw3, gb3 = zeros_mat(self.out_dim, self.h2), [0.0] * self.out_dim

                for idx in batch:
                    x = X[idx]
                    target = y[idx]
                    z1, a1, z2, a2, probs = self.forward(x)

                    dz3 = [probs[k] - (1.0 if k == target else 0.0) for k in range(self.out_dim)]
                    for k in range(self.out_dim):
                        gb3[k] += dz3[k]
                        for j in range(self.h2):
                            gw3[k][j] += dz3[k] * a2[j]

                    da2 = [sum(self.w3[k][j] * dz3[k] for k in range(self.out_dim)) for j in range(self.h2)]
                    dz2 = [da2[j] if z2[j] > 0.0 else 0.0 for j in range(self.h2)]
                    for j in range(self.h2):
                        gb2[j] += dz2[j]
                        for i in range(self.h1):
                            gw2[j][i] += dz2[j] * a1[i]

                    da1 = [sum(self.w2[j][i] * dz2[j] for j in range(self.h2)) for i in range(self.h1)]
                    dz1 = [da1[i] if z1[i] > 0.0 else 0.0 for i in range(self.h1)]
                    for i in range(self.h1):
                        gb1[i] += dz1[i]
                        for m in range(self.in_dim):
                            gw1[i][m] += dz1[i] * x[m]

                step += 1
                inv_bs = 1.0 / bs
                bc1 = 1.0 - (b1_adam ** step)
                bc2 = 1.0 - (b2_adam ** step)

                def update_mat(w, g, m, v):
                    for r in range(len(w)):
                        for c in range(len(w[0])):
                            grad = g[r][c] * inv_bs + l2 * w[r][c]
                            m[r][c] = b1_adam * m[r][c] + (1.0 - b1_adam) * grad
                            v[r][c] = b2_adam * v[r][c] + (1.0 - b2_adam) * (grad * grad)
                            mhat = m[r][c] / bc1
                            vhat = v[r][c] / bc2
                            w[r][c] -= lr * mhat / (math.sqrt(vhat) + eps)

                def update_vec(b, g, m, v):
                    for r in range(len(b)):
                        grad = g[r] * inv_bs
                        m[r] = b1_adam * m[r] + (1.0 - b1_adam) * grad
                        v[r] = b2_adam * v[r] + (1.0 - b2_adam) * (grad * grad)
                        mhat = m[r] / bc1
                        vhat = v[r] / bc2
                        b[r] -= lr * mhat / (math.sqrt(vhat) + eps)

                update_mat(self.w1, gw1, mw1, vw1)
                update_vec(self.b1, gb1, mb1, vb1)
                update_mat(self.w2, gw2, mw2, vw2)
                update_vec(self.b2, gb2, mb2, vb2)
                update_mat(self.w3, gw3, mw3, vw3)
                update_vec(self.b3, gb3, mb3, vb3)


def evaluate(model, X, y):
    cm = [[0, 0, 0] for _ in range(3)]
    correct = 0
    loss_sum = 0.0
    for x, target in zip(X, y):
        probs = model.predict_probs(x)
        pred = probs.index(max(probs))
        cm[target][pred] += 1
        if pred == target:
            correct += 1
        loss_sum += -math.log(max(probs[target], 1e-12))

    n = len(y)
    acc = correct / n
    precisions, recalls, f1s = [], [], []
    per_class = []
    for c in range(3):
        tp = cm[c][c]
        fp = sum(cm[r][c] for r in range(3)) - tp
        fn = sum(cm[c][k] for k in range(3)) - tp
        p = tp / (tp + fp) if (tp + fp) > 0 else 0.0
        r = tp / (tp + fn) if (tp + fn) > 0 else 0.0
        f1 = (2 * p * r / (p + r)) if (p + r) > 0 else 0.0
        precisions.append(p)
        recalls.append(r)
        f1s.append(f1)
        per_class.append({
            "className": CLASSES[c],
            "precision": round(p, 4),
            "recall": round(r, 4),
            "f1": round(f1, 4),
            "support": sum(cm[c]),
        })

    return {
        "accuracy": round(acc, 4),
        "loss": round(loss_sum / n, 4),
        "macroPrecision": round(sum(precisions) / 3, 4),
        "macroRecall": round(sum(recalls) / 3, 4),
        "macroF1": round(sum(f1s) / 3, 4),
        "confusionMatrix": cm,
        "perClass": per_class,
        "testSamples": n,
    }


def round_mat(m):
    return [[round(v, 6) for v in row] for row in m]


def main():
    csv_path = "ml/accident_sensor_dataset.csv"
    asset_path = "app/src/main/assets/roadsafe_ml_model.json"

    rows = generate_dataset(csv_path, n_per_class=600)
    missing_count = sum(1 for r in rows for f in ALL_FEATURES if r[f] is None)
    train_rows, test_rows = stratified_split(rows, test_ratio=0.20)

    print(f"Dataset generated: {len(rows)} rows | Missing values: {missing_count}")
    print(f"Split -> Train: {len(train_rows)}, Test: {len(test_rows)}")

    selected_features, rfe_ranking = run_random_forest_rfe(
        train_rows, ALL_FEATURES, target_k=TARGET_RFE_FEATURES, n_trees=15
    )
    print(f"RF-RFE Selected ({len(selected_features)}/{len(ALL_FEATURES)}): {selected_features}")

    means, stds = fit_scaler(train_rows, selected_features)

    def transform(rs):
        return [[(r[f] - means[f]) / stds[f] for f in selected_features] for r in rs]

    X_train = transform(train_rows)
    y_train = [r["label"] for r in train_rows]
    X_test = transform(test_rows)
    y_test = [r["label"] for r in test_rows]

    mlp = DeepMLP(in_dim=len(selected_features), h1=20, h2=12, out_dim=3)
    mlp.fit(X_train, y_train, epochs=90, lr=0.012, batch_size=32, l2=1e-4)

    train_metrics = evaluate(mlp, X_train, y_train)
    test_metrics = evaluate(mlp, X_test, y_test)
    print(f"Train Accuracy: {train_metrics['accuracy']:.4f} | Loss: {train_metrics['loss']:.4f}")
    print(f"Test  Accuracy: {test_metrics['accuracy']:.4f} | Macro F1: {test_metrics['macroF1']:.4f}")
    print(f"Confusion Matrix: {test_metrics['confusionMatrix']}")

    artifact = {
        "modelName": "RoadSafe Hybrid RF-RFE + Deep MLP",
        "version": "1.0.0",
        "architecture": f"{len(selected_features)} -> 20 (ReLU) -> 12 (ReLU) -> 3 (Softmax)",
        "datasetDescription": "Synthetic physics-inspired IoT accelerometer/vibration benchmark dataset (1,800 samples, 600 per class, stratified 80/20 split). Not real-world crash-test data.",
        "totalSamples": len(rows),
        "trainSamples": len(train_rows),
        "testSamples": len(test_rows),
        "missingValuesFound": missing_count,
        "allFeatures": ALL_FEATURES,
        "selectedFeatures": selected_features,
        "rfeRanking": rfe_ranking,
        "classes": CLASSES,
        "scalerMean": [round(means[f], 6) for f in selected_features],
        "scalerStd": [round(stds[f], 6) for f in selected_features],
        "weights": {
            "w1": round_mat(mlp.w1),
            "b1": [round(v, 6) for v in mlp.b1],
            "w2": round_mat(mlp.w2),
            "b2": [round(v, 6) for v in mlp.b2],
            "w3": round_mat(mlp.w3),
            "b3": [round(v, 6) for v in mlp.b3],
        },
        "trainMetrics": train_metrics,
        "testMetrics": test_metrics,
    }

    os.makedirs(os.path.dirname(asset_path), exist_ok=True)
    with open(asset_path, "w") as f:
        json.dump(artifact, f, indent=2)
    print(f"Saved trained model artifact to {asset_path}")


if __name__ == "__main__":
    main()
