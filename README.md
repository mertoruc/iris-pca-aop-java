# Iris PCA with Java Dynamic Proxy AOP

This project applies **Principal Component Analysis (PCA)** on the **Iris dataset** in **Java** and monitors the execution pipeline using an **Aspect-Oriented Programming (AOP)** approach built with `java.lang.reflect.Proxy` and `InvocationHandler`.

## Features

### Iris Dataset & PCA Pipeline
- **Dataset Coverage:** Uses the standard 150-sample, 4-feature Iris dataset across 3 classes (`setosa`, `versicolor`, `virginica`, 50 samples per class) with features `sepal length (cm)`, `sepal width (cm)`, `petal length (cm)`, and `petal width (cm)`.
- **Preprocessing:** Handles missing values (`NaN`) via column mean imputation and applies Z-score standardization (`mean = 0`, `std = 1`) before dimensionality reduction.
- **PCA Execution:** Computes the covariance matrix, performs symmetric eigenvalue/eigenvector decomposition via the Jacobi method, sorts components by explained variance ratio, and projects data onto `nComponents`.
- **Visualization:** Generates a two-panel SVG chart (`iris_pca_analiz.svg`) showing the 2D component projection (`PC1` vs `PC2`) and the explained variance percentage per component.

### AOP Cross-Cutting Concerns
- **Method Timing:** Measures execution time in milliseconds using `System.nanoTime()`.
- **Input Validation:** Validates dataset structure, non-empty matrices, component bounds, and visualization parameters before target method execution.
- **Logging:** Writes structured, timestamped logs (`INFO` and `ERROR`) to both console and `aop_execution.log`.
- **Error Handling:** Catches validation and runtime exceptions, logs the error details, records the failure status in metrics, and rethrows cleanly.
- **Performance Metrics:** Tracks method duration, heap memory delta (`KB`), and execution status in `PerformanceMetricsStore`.

## Project Structure

```text
.
├── IrisPcaAopApp.java
└── README.md
