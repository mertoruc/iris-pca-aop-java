import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class IrisPcaAopApp {

    public static class IrisDataset {
        public final String[] featureNames = {
            "sepal length (cm)",
            "sepal width (cm)",
            "petal length (cm)",
            "petal width (cm)"
        };
        public final String[] targetNames = {"setosa", "versicolor", "virginica"};
        public final double[][] data;
        public final int[] targets;

        public IrisDataset(double[][] data, int[] targets) {
            this.data = data;
            this.targets = targets;
        }
    }

    public static class PcaResult {
        public final double[][] projectedData;
        public final double[] explainedVariance;
        public final double[] explainedVarianceRatio;
        public final int nComponents;

        public PcaResult(
                double[][] projectedData,
                double[] explainedVariance,
                double[] explainedVarianceRatio,
                int nComponents) {
            this.projectedData = projectedData;
            this.explainedVariance = explainedVariance;
            this.explainedVarianceRatio = explainedVarianceRatio;
            this.nComponents = nComponents;
        }
    }

    public static class MetricRecord {
        public final String methodName;
        public final double durationMs;
        public final double usedMemoryKb;
        public final String status;
        public final String errorMessage;

        public MetricRecord(
                String methodName,
                double durationMs,
                double usedMemoryKb,
                String status,
                String errorMessage) {
            this.methodName = methodName;
            this.durationMs = durationMs;
            this.usedMemoryKb = usedMemoryKb;
            this.status = status;
            this.errorMessage = errorMessage;
        }
    }

    public static class PerformanceMetricsStore {
        private final List<MetricRecord> records = new ArrayList<>();

        public void addRecord(MetricRecord record) {
            records.add(record);
        }

        public List<MetricRecord> getRecords() {
            return records;
        }

        public void printSummaryTable() {
            System.out.println("\n--- AOP PERFORMANS METRIKLERI ---");
            System.out.printf(
                    Locale.US,
                    "%-22s | %-12s | %-14s | %-8s | %s%n",
                    "Metod", "Sure (ms)", "Bellek (KB)", "Durum", "Hata");
            System.out.println("-------------------------------------------------------------------------------");
            for (MetricRecord r : records) {
                System.out.printf(
                        Locale.US,
                        "%-22s | %-12.4f | %-14.2f | %-8s | %s%n",
                        r.methodName, r.durationMs, r.usedMemoryKb, r.status, r.errorMessage);
            }
        }
    }

    public static class AopLogger {
        private final String logFilePath;
        private final DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

        public AopLogger(String logFilePath) throws IOException {
            this.logFilePath = logFilePath;
            try (PrintWriter writer = new PrintWriter(new FileWriter(this.logFilePath, false))) {
                writer.println("=== AOP EXECUTION LOG BASLANGICI ===");
            }
        }

        public synchronized void log(String level, String message) {
            String timestamp = LocalDateTime.now().format(formatter);
            String line = timestamp + " | " + level + " | " + message;
            System.out.println(line);
            try (PrintWriter writer = new PrintWriter(new FileWriter(logFilePath, true))) {
                writer.println(line);
            } catch (IOException e) {
                System.err.println("Log dosyasina yazma hatasi: " + e.getMessage());
            }
        }
    }

    public interface IPcaService {
        IrisDataset loadDataset();

        double[][] preprocessData(IrisDataset dataset);

        PcaResult applyPca(double[][] scaledData, int nComponents);

        String visualizePca(IrisDataset dataset, PcaResult pcaResult, String outputPath);
    }

    public static class IrisPcaService implements IPcaService {

        @Override
        public IrisDataset loadDataset() {
            // Standart 150 satir x 4 ozellik Iris veri seti (50 setosa, 50 versicolor, 50 virginica)
            double[][] raw = {
                {5.1, 3.5, 1.4, 0.2}, {4.9, 3.0, 1.4, 0.2}, {4.7, 3.2, 1.3, 0.2}, {4.6, 3.1, 1.5, 0.2}, {5.0, 3.6, 1.4, 0.2},
                {5.4, 3.9, 1.7, 0.4}, {4.6, 3.4, 1.4, 0.3}, {5.0, 3.4, 1.5, 0.2}, {4.4, 2.9, 1.4, 0.2}, {4.9, 3.1, 1.5, 0.1},
                {5.4, 3.7, 1.5, 0.2}, {4.8, 3.4, 1.6, 0.2}, {4.8, 3.0, 1.4, 0.1}, {4.3, 3.0, 1.1, 0.1}, {5.8, 4.0, 1.2, 0.2},
                {5.7, 4.4, 1.5, 0.4}, {5.4, 3.9, 1.3, 0.4}, {5.1, 3.5, 1.4, 0.3}, {5.7, 3.8, 1.7, 0.3}, {5.1, 3.8, 1.5, 0.3},
                {5.4, 3.4, 1.7, 0.2}, {5.1, 3.7, 1.5, 0.4}, {4.6, 3.6, 1.0, 0.2}, {5.1, 3.3, 1.7, 0.5}, {4.8, 3.4, 1.9, 0.2},
                {5.0, 3.0, 1.6, 0.2}, {5.0, 3.4, 1.6, 0.4}, {5.2, 3.5, 1.5, 0.2}, {5.2, 3.4, 1.4, 0.2}, {4.7, 3.2, 1.6, 0.2},
                {4.8, 3.1, 1.6, 0.2}, {5.4, 3.4, 1.5, 0.4}, {5.2, 4.1, 1.5, 0.1}, {5.5, 4.2, 1.4, 0.2}, {4.9, 3.1, 1.5, 0.2},
                {5.0, 3.2, 1.2, 0.2}, {5.5, 3.5, 1.3, 0.2}, {4.9, 3.6, 1.4, 0.1}, {4.4, 3.0, 1.3, 0.2}, {5.1, 3.4, 1.5, 0.2},
                {5.0, 3.5, 1.3, 0.3}, {4.5, 2.3, 1.3, 0.3}, {4.4, 3.2, 1.3, 0.2}, {5.0, 3.5, 1.6, 0.6}, {5.1, 3.8, 1.9, 0.4},
                {4.8, 3.0, 1.4, 0.3}, {5.1, 3.8, 1.6, 0.2}, {4.6, 3.2, 1.4, 0.2}, {5.3, 3.7, 1.5, 0.2}, {5.0, 3.3, 1.4, 0.2},

                {7.0, 3.2, 4.7, 1.4}, {6.4, 3.2, 4.5, 1.5}, {6.9, 3.1, 4.9, 1.5}, {5.5, 2.3, 4.0, 1.3}, {6.5, 2.8, 4.6, 1.5},
                {5.7, 2.8, 4.5, 1.3}, {6.3, 3.3, 4.7, 1.6}, {4.9, 2.4, 3.3, 1.0}, {6.6, 2.9, 4.6, 1.3}, {5.2, 2.7, 3.9, 1.4},
                {5.0, 2.0, 3.5, 1.0}, {5.9, 3.0, 4.2, 1.5}, {6.0, 2.2, 4.0, 1.0}, {6.1, 2.9, 4.7, 1.4}, {5.6, 2.9, 3.6, 1.3},
                {6.7, 3.1, 4.4, 1.4}, {5.6, 3.0, 4.5, 1.5}, {5.8, 2.7, 4.1, 1.0}, {6.2, 2.2, 4.5, 1.5}, {5.6, 2.5, 3.9, 1.1},
                {5.9, 3.2, 4.8, 1.8}, {6.1, 2.8, 4.0, 1.3}, {6.3, 2.5, 4.9, 1.5}, {6.1, 2.8, 4.7, 1.2}, {6.4, 2.9, 4.3, 1.3},
                {6.6, 3.0, 4.4, 1.4}, {6.8, 2.8, 4.8, 1.4}, {6.7, 3.0, 5.0, 1.7}, {6.0, 2.9, 4.5, 1.5}, {5.7, 2.6, 3.5, 1.0},
                {5.5, 2.4, 3.8, 1.1}, {5.5, 2.4, 3.7, 1.0}, {5.8, 2.7, 3.9, 1.2}, {6.0, 2.7, 5.1, 1.6}, {5.4, 3.0, 4.5, 1.5},
                {6.0, 3.4, 4.5, 1.6}, {6.7, 3.1, 4.7, 1.5}, {6.3, 2.3, 4.4, 1.3}, {5.6, 3.0, 4.1, 1.3}, {5.5, 2.5, 4.0, 1.3},
                {5.5, 2.6, 4.4, 1.2}, {6.1, 3.0, 4.6, 1.4}, {5.8, 2.6, 4.0, 1.2}, {5.0, 2.3, 3.3, 1.0}, {5.6, 2.7, 4.2, 1.3},
                {5.7, 3.0, 4.2, 1.2}, {5.7, 2.9, 4.2, 1.3}, {6.2, 2.9, 4.3, 1.3}, {5.1, 2.5, 3.0, 1.1}, {5.7, 2.8, 4.1, 1.3},

                {6.3, 3.3, 6.0, 2.5}, {5.8, 2.7, 5.1, 1.9}, {7.1, 3.0, 5.9, 2.1}, {6.3, 2.9, 5.6, 1.8}, {6.5, 3.0, 5.8, 2.2},
                {7.6, 3.0, 6.6, 2.1}, {4.9, 2.5, 4.5, 1.7}, {7.3, 2.9, 6.3, 1.8}, {6.7, 2.5, 5.8, 1.8}, {7.2, 3.6, 6.1, 2.5},
                {6.5, 3.2, 5.1, 2.0}, {6.4, 2.7, 5.3, 1.9}, {6.8, 3.0, 5.5, 2.1}, {5.7, 2.5, 5.0, 2.0}, {5.8, 2.8, 5.1, 2.4},
                {6.4, 3.2, 5.3, 2.3}, {6.5, 3.0, 5.5, 1.8}, {7.7, 3.8, 6.7, 2.2}, {7.7, 2.6, 6.9, 2.3}, {6.0, 2.2, 5.0, 1.5},
                {6.9, 3.2, 5.7, 2.3}, {5.6, 2.8, 4.9, 2.0}, {7.7, 2.8, 6.7, 2.0}, {6.3, 2.7, 4.9, 1.8}, {6.7, 3.3, 5.7, 2.1},
                {7.2, 3.2, 6.0, 1.8}, {6.2, 2.8, 4.8, 1.8}, {6.1, 3.0, 4.9, 1.8}, {6.4, 2.8, 5.6, 2.1}, {7.2, 3.0, 5.8, 1.6},
                {7.4, 2.8, 6.1, 1.9}, {7.9, 3.8, 6.4, 2.0}, {6.4, 2.8, 5.6, 2.2}, {6.3, 2.8, 5.1, 1.5}, {6.1, 2.6, 5.6, 1.4},
                {7.7, 3.0, 6.1, 2.3}, {6.3, 3.4, 5.6, 2.4}, {6.4, 3.1, 5.5, 1.8}, {6.0, 3.0, 4.8, 1.8}, {6.9, 3.1, 5.4, 2.1},
                {6.7, 3.1, 5.6, 2.4}, {6.9, 3.1, 5.1, 2.3}, {5.8, 2.7, 5.1, 1.9}, {6.8, 3.2, 5.9, 2.3}, {6.7, 3.3, 5.7, 2.5},
                {6.7, 3.0, 5.2, 2.3}, {6.3, 2.5, 5.0, 1.9}, {6.5, 3.0, 5.2, 2.0}, {6.2, 3.4, 5.4, 2.3}, {5.9, 3.0, 5.1, 1.8}
            };

            int[] targets = new int[raw.length];
            for (int i = 0; i < raw.length; i++) {
                if (i < 50) targets[i] = 0;
                else if (i < 100) targets[i] = 1;
                else targets[i] = 2;
            }
            return new IrisDataset(raw, targets);
        }

        @Override
        public double[][] preprocessData(IrisDataset dataset) {
            int n = dataset.data.length;
            int m = dataset.data[0].length;
            double[][] cleaned = new double[n][m];

            // NaN varsa sutun ortalamasi ile doldurma ve kopyalama
            for (int j = 0; j < m; j++) {
                double sum = 0.0;
                int count = 0;
                for (int i = 0; i < n; i++) {
                    double val = dataset.data[i][j];
                    if (!Double.isNaN(val)) {
                        sum += val;
                        count++;
                    }
                }
                double colMean = (count > 0) ? (sum / count) : 0.0;
                for (int i = 0; i < n; i++) {
                    cleaned[i][j] = Double.isNaN(dataset.data[i][j]) ? colMean : dataset.data[i][j];
                }
            }

            // Z-score standartlastirma: (x - mean) / std
            double[][] scaled = new double[n][m];
            for (int j = 0; j < m; j++) {
                double mean = 0.0;
                for (int i = 0; i < n; i++) {
                    mean += cleaned[i][j];
                }
                mean /= n;

                double sqDiffSum = 0.0;
                for (int i = 0; i < n; i++) {
                    double diff = cleaned[i][j] - mean;
                    sqDiffSum += diff * diff;
                }
                double std = Math.sqrt(sqDiffSum / (n - 1));
                if (std == 0.0) std = 1.0;

                for (int i = 0; i < n; i++) {
                    scaled[i][j] = (cleaned[i][j] - mean) / std;
                }
            }
            return scaled;
        }

        @Override
        public PcaResult applyPca(double[][] scaledData, int nComponents) {
            int n = scaledData.length;
            int m = scaledData[0].length;

            // Kovaryans matrisi: (1 / (n - 1)) * (X^T * X)
            double[][] cov = new double[m][m];
            for (int i = 0; i < m; i++) {
                for (int j = i; j < m; j++) {
                    double sum = 0.0;
                    for (int k = 0; k < n; k++) {
                        sum += scaledData[k][i] * scaledData[k][j];
                    }
                    double val = sum / (n - 1);
                    cov[i][j] = val;
                    cov[j][i] = val;
                }
            }

            // Simetrik matris icin Jacobi ozdeger ve ozvektor ayrismasi
            double[][] eigenvectors = identityMatrix(m);
            double[][] a = copyMatrix(cov);
            int maxIter = 100;
            for (int iter = 0; iter < maxIter; iter++) {
                int p = 0, q = 1;
                double maxOffDiag = 0.0;
                for (int i = 0; i < m; i++) {
                    for (int j = i + 1; j < m; j++) {
                        double absVal = Math.abs(a[i][j]);
                        if (absVal > maxOffDiag) {
                            maxOffDiag = absVal;
                            p = i;
                            q = j;
                        }
                    }
                }
                if (maxOffDiag < 1e-12) break;

                double app = a[p][p];
                double aqq = a[q][q];
                double apq = a[p][q];

                double tau = (aqq - app) / (2.0 * apq);
                double t = (tau >= 0)
                        ? 1.0 / (tau + Math.sqrt(1.0 + tau * tau))
                        : -1.0 / (-tau + Math.sqrt(1.0 + tau * tau));
                double c = 1.0 / Math.sqrt(1.0 + t * t);
                double s = t * c;

                a[p][p] = app - t * apq;
                a[q][q] = aqq + t * apq;
                a[p][q] = 0.0;
                a[q][p] = 0.0;

                for (int r = 0; r < m; r++) {
                    if (r != p && r != q) {
                        double arp = a[r][p];
                        double arq = a[r][q];
                        a[r][p] = c * arp - s * arq;
                        a[p][r] = a[r][p];
                        a[r][q] = s * arp + c * arq;
                        a[q][r] = a[r][q];
                    }
                }

                for (int r = 0; r < m; r++) {
                    double vrp = eigenvectors[r][p];
                    double vrq = eigenvectors[r][q];
                    eigenvectors[r][p] = c * vrp - s * vrq;
                    eigenvectors[r][q] = s * vrp + c * vrq;
                }
            }

            double[] eigenvalues = new double[m];
            for (int i = 0; i < m; i++) {
                eigenvalues[i] = Math.max(0.0, a[i][i]);
            }

            // Ozdegerleri buyukten kucuge sirala
            Integer[] indices = new Integer[m];
            for (int i = 0; i < m; i++) indices[i] = i;
            Arrays.sort(indices, (x, y) -> Double.compare(eigenvalues[y], eigenvalues[x]));

            double[] sortedEigenvalues = new double[m];
            double[][] sortedVectors = new double[m][m];
            double totalVariance = 0.0;
            for (int i = 0; i < m; i++) {
                sortedEigenvalues[i] = eigenvalues[indices[i]];
                totalVariance += sortedEigenvalues[i];
                for (int r = 0; r < m; r++) {
                    sortedVectors[r][i] = eigenvectors[r][indices[i]];
                }
            }

            double[] explainedRatio = new double[m];
            for (int i = 0; i < m; i++) {
                explainedRatio[i] = (totalVariance > 0.0) ? (sortedEigenvalues[i] / totalVariance) : 0.0;
            }

            // Ilk nComponents ozvektor uzerine veri projeksiyonu: X_proj = X * W_k
            double[][] projected = new double[n][nComponents];
            for (int i = 0; i < n; i++) {
                for (int k = 0; k < nComponents; k++) {
                    double sum = 0.0;
                    for (int j = 0; j < m; j++) {
                        sum += scaledData[i][j] * sortedVectors[j][k];
                    }
                    projected[i][k] = sum;
                }
            }

            return new PcaResult(projected, sortedEigenvalues, explainedRatio, nComponents);
        }

        @Override
        public String visualizePca(IrisDataset dataset, PcaResult pcaResult, String outputPath) {
            int n = pcaResult.projectedData.length;
            double minX = Double.POSITIVE_INFINITY, maxX = Double.NEGATIVE_INFINITY;
            double minY = Double.POSITIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;

            for (int i = 0; i < n; i++) {
                double x = pcaResult.projectedData[i][0];
                double y = (pcaResult.nComponents > 1) ? pcaResult.projectedData[i][1] : 0.0;
                if (x < minX) minX = x;
                if (x > maxX) maxX = x;
                if (y < minY) minY = y;
                if (y > maxY) maxY = y;
            }

            String[] colors = {"#2563eb", "#16a34a", "#dc2626"};
            StringBuilder svg = new StringBuilder();
            svg.append("<svg xmlns='http://www.w3.org/2000/svg' width='1050' height='460' viewBox='0 0 1050 460'>\n");
            svg.append("  <rect width='1050' height='460' fill='#ffffff'/>\n");

            // Sol panel: PC1 vs PC2 Scatter Plot
            svg.append("  <text x='260' y='32' font-size='16' font-family='Arial' font-weight='bold' text-anchor='middle'>Iris PCA 2D Projeksiyon (PC1 vs PC2)</text>\n");
            svg.append("  <rect x='60' y='55' width='400' height='340' fill='#f8fafc' stroke='#cbd5e1'/>\n");

            for (int i = 0; i < n; i++) {
                double px = pcaResult.projectedData[i][0];
                double py = (pcaResult.nComponents > 1) ? pcaResult.projectedData[i][1] : 0.0;
                double cx = 80 + ((px - minX) / (maxX - minX + 1e-9)) * 360;
                double cy = 375 - ((py - minY) / (maxY - minY + 1e-9)) * 300;
                String color = colors[dataset.targets[i] % colors.length];
                svg.append(String.format(
                        Locale.US,
                        "  <circle cx='%.1f' cy='%.1f' r='4.5' fill='%s' opacity='0.82' stroke='#111827' stroke-width='0.6'/>\n",
                        cx, cy, color));
            }

            svg.append(String.format(
                    Locale.US,
                    "  <text x='260' y='425' font-size='12' font-family='Arial' text-anchor='middle'>PC1 (%.2f%% Varyans)</text>\n",
                    pcaResult.explainedVarianceRatio[0] * 100.0));
            double pc2Ratio = (pcaResult.explainedVarianceRatio.length > 1)
                    ? pcaResult.explainedVarianceRatio[1] * 100.0
                    : 0.0;
            svg.append(String.format(
                    Locale.US,
                    "  <text x='260' y='443' font-size='12' font-family='Arial' text-anchor='middle'>PC2 (%.2f%% Varyans)</text>\n",
                    pc2Ratio));

            // Lejant
            for (int t = 0; t < dataset.targetNames.length; t++) {
                int lx = 85 + t * 125;
                svg.append(String.format(
                        Locale.US,
                        "  <circle cx='%d' cy='72' r='5' fill='%s'/>\n  <text x='%d' y='76' font-size='12' font-family='Arial'>%s</text>\n",
                        lx, colors[t], lx + 10, dataset.targetNames[t]));
            }

            // Sag panel: Aciklanan Varyans Orani Bar Grafigi
            svg.append("  <text x='770' y='32' font-size='16' font-family='Arial' font-weight='bold' text-anchor='middle'>Bilesenlerin Acikladigi Varyans (%%)</text>\n");
            svg.append("  <rect x='540' y='55' width='460' height='340' fill='#f8fafc' stroke='#cbd5e1'/>\n");

            int kCount = pcaResult.explainedVarianceRatio.length;
            double barAreaWidth = 380.0 / kCount;
            for (int i = 0; i < kCount; i++) {
                double pct = pcaResult.explainedVarianceRatio[i] * 100.0;
                double barHeight = (pct / 100.0) * 260.0;
                double bx = 580 + i * barAreaWidth + 15;
                double by = 375 - barHeight;
                double bw = Math.max(25.0, barAreaWidth - 30);
                svg.append(String.format(
                        Locale.US,
                        "  <rect x='%.1f' y='%.1f' width='%.1f' height='%.1f' fill='#0284c7' stroke='#0f172a'/>\n",
                        bx, by, bw, barHeight));
                svg.append(String.format(
                        Locale.US,
                        "  <text x='%.1f' y='%.1f' font-size='11' font-family='Arial' text-anchor='middle'>%.1f%%</text>\n",
                        bx + bw / 2.0, by - 6, pct));
                svg.append(String.format(
                        Locale.US,
                        "  <text x='%.1f' y='393' font-size='12' font-family='Arial' text-anchor='middle'>PC%d</text>\n",
                        bx + bw / 2.0, i + 1));
            }

            svg.append("</svg>\n");

            try (PrintWriter out = new PrintWriter(new FileWriter(outputPath))) {
                out.print(svg.toString());
            } catch (IOException e) {
                throw new RuntimeException("SVG dosyasi kaydedilemedi: " + e.getMessage(), e);
            }
            return outputPath;
        }

        private static double[][] identityMatrix(int size) {
            double[][] mat = new double[size][size];
            for (int i = 0; i < size; i++) mat[i][i] = 1.0;
            return mat;
        }

        private static double[][] copyMatrix(double[][] src) {
            double[][] dst = new double[src.length][];
            for (int i = 0; i < src.length; i++) {
                dst[i] = Arrays.copyOf(src[i], src[i].length);
            }
            return dst;
        }
    }

    public static class PcaAspectHandler implements InvocationHandler {
        private final Object target;
        private final AopLogger logger;
        private final PerformanceMetricsStore metricsStore;

        public PcaAspectHandler(Object target, AopLogger logger, PerformanceMetricsStore metricsStore) {
            this.target = target;
            this.logger = logger;
            this.metricsStore = metricsStore;
        }

        public static IPcaService createProxy(
                IPcaService target, AopLogger logger, PerformanceMetricsStore metricsStore) {
            return (IPcaService) Proxy.newProxyInstance(
                    IPcaService.class.getClassLoader(),
                    new Class<?>[] {IPcaService.class},
                    new PcaAspectHandler(target, logger, metricsStore));
        }

        private void validateArguments(String methodName, Object[] args) {
            if ("preprocessData".equals(methodName)) {
                if (args == null || args.length < 1 || !(args[0] instanceof IrisDataset)) {
                    throw new IllegalArgumentException("On isleme icin gecerli bir IrisDataset nesnesi gereklidir.");
                }
                IrisDataset ds = (IrisDataset) args[0];
                if (ds.data == null || ds.data.length == 0 || ds.data[0].length == 0) {
                    throw new IllegalArgumentException("Iris veri seti bos olamaz.");
                }
            } else if ("applyPca".equals(methodName)) {
                if (args == null || args.length < 2 || !(args[0] instanceof double[][])) {
                    throw new IllegalArgumentException("PCA icin iki boyutlu olceklenmis veri matrisi gereklidir.");
                }
                double[][] scaled = (double[][]) args[0];
                if (scaled.length == 0 || scaled[0].length == 0) {
                    throw new IllegalArgumentException("Olceklenmis veri matrisi bos olamaz.");
                }
                int nComp = (Integer) args[1];
                if (nComp < 1 || nComp > scaled[0].length) {
                    throw new IllegalArgumentException(
                            "nComponents degeri 1 ile " + scaled[0].length + " arasinda olmalidir.");
                }
            } else if ("visualizePca".equals(methodName)) {
                if (args == null || args.length < 3
                        || !(args[0] instanceof IrisDataset)
                        || !(args[1] instanceof PcaResult)
                        || !(args[2] instanceof String)
                        || ((String) args[2]).trim().isEmpty()) {
                    throw new IllegalArgumentException("Gorsellestirme icin gecerli veri, PCA sonucu ve dosya yolu gereklidir.");
                }
            }
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String methodName = method.getName();
            logger.log("INFO", "[STEP-START] '" + methodName + "' metodu cagirildi.");

            Runtime runtime = Runtime.getRuntime();
            long memBefore = runtime.totalMemory() - runtime.freeMemory();
            long startNs = System.nanoTime();

            String status = "SUCCESS";
            String errorMsg = "";

            try {
                validateArguments(methodName, args);
                logger.log("INFO", "[VALIDATION-OK] '" + methodName + "' girdi dogrulamasi basarili.");

                Object result = method.invoke(target, args);
                return result;

            } catch (InvocationTargetException ite) {
                Throwable cause = ite.getTargetException();
                status = "ERROR";
                errorMsg = cause.getMessage() != null ? cause.getMessage() : cause.toString();
                logger.log("ERROR", "[ERROR-HANDLED] '" + methodName + "' icinde hata: " + errorMsg);
                throw cause;

            } catch (Exception ex) {
                status = "ERROR";
                errorMsg = ex.getMessage() != null ? ex.getMessage() : ex.toString();
                logger.log("ERROR", "[ERROR-HANDLED] '" + methodName + "' icinde hata: " + errorMsg);
                throw ex;

            } finally {
                long elapsedNs = System.nanoTime() - startNs;
                double durationMs = elapsedNs / 1_000_000.0;
                long memAfter = runtime.totalMemory() - runtime.freeMemory();
                double usedKb = Math.max(0.0, (memAfter - memBefore) / 1024.0);

                metricsStore.addRecord(
                        new MetricRecord(methodName, durationMs, usedKb, status, errorMsg));

                logger.log(
                        "INFO",
                        String.format(
                                Locale.US,
                                "[STEP-END] '%s' tamamlandi | Durum: %s | Sure: %.4f ms | Bellek Fark: %.2f KB",
                                methodName, status, durationMs, usedKb));
            }
        }
    }

    private static void printDatasetSummary(IrisDataset ds) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String name : ds.targetNames) counts.put(name, 0);
        for (int t : ds.targets) {
            String key = ds.targetNames[t];
            counts.put(key, counts.get(key) + 1);
        }

        System.out.println("\n--- IRIS VERI SETI KAPSAMI ---");
        System.out.println("Gozlem (Satir) Sayisi: " + ds.data.length);
        System.out.println("Ozellik (Sutun) Sayisi: " + ds.featureNames.length);
        System.out.println("Ozellikler: " + Arrays.toString(ds.featureNames));
        System.out.println("Siniflar ve Dagilimi: " + counts);
    }

    public static void main(String[] args) throws Exception {
        AopLogger logger = new AopLogger("aop_execution.log");
        PerformanceMetricsStore metricsStore = new PerformanceMetricsStore();
        IPcaService rawService = new IrisPcaService();
        IPcaService pcaProxy = PcaAspectHandler.createProxy(rawService, logger, metricsStore);

        // 1. Veri setini yukle ve kapsami goster
        IrisDataset dataset = pcaProxy.loadDataset();
        printDatasetSummary(dataset);

        // 2. Veri on isleme ve standartlastirma
        double[][] scaledData = pcaProxy.preprocessData(dataset);

        // 3. PCA analizi (2 temel bilesen ile)
        PcaResult pcaResult = pcaProxy.applyPca(scaledData, 2);
        System.out.println("\n--- PCA VARYANS SONUCLARI ---");
        double cumVar = 0.0;
        for (int i = 0; i < pcaResult.explainedVarianceRatio.length; i++) {
            double pct = pcaResult.explainedVarianceRatio[i] * 100.0;
            cumVar += pct;
            System.out.printf(Locale.US, "PC%d: %.2f%% varyans (Ozdeger: %.4f)%n",
                    i + 1, pct, pcaResult.explainedVariance[i]);
        }
        System.out.printf(Locale.US, "Ilk %d bilesenin acikladigi toplam varyans: %.2f%%%n",
                pcaResult.nComponents,
                (pcaResult.explainedVarianceRatio[0] + pcaResult.explainedVarianceRatio[1]) * 100.0);
        System.out.printf(Locale.US, "Tum bilesenlerin toplami: %.2f%%%n", cumVar);

        // 4. Sonuclari gorsellestir (SVG ciktisi)
        String svgPath = pcaProxy.visualizePca(dataset, pcaResult, "iris_pca_analiz.svg");
        System.out.println("\nGrafik dosyasi olusturuldu: " + svgPath);

        // 5. AOP performans metriklerini yazdir
        metricsStore.printSummaryTable();

        // 6. Hata yonetimi testi (gecersiz bilesen sayisi)
        System.out.println("\n--- HATA YONETIMI TESTI ---");
        try {
            pcaProxy.applyPca(scaledData, 10);
        } catch (IllegalArgumentException ex) {
            System.out.println("Yakalanan beklenen hata: " + ex.getMessage());
        }

        metricsStore.printSummaryTable();
    }
}