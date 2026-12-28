package by.bsuir.dsa.csv2026.gr551001.Борисевич;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class Solution {

    public static void main(String[] args) throws IOException {
        StringBuilder input = new StringBuilder();
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line;

        while ((line = reader.readLine()) != null) {
            input.append(line).append('\n');
        }

        String samplesText = extractValue(input.toString(),
                "samples\\s*=\\s*\\[(.*?)\\]", "samples");
        String sampleRateText = extractValue(input.toString(),
                "sampleRate\\s*=\\s*(\\d+)", "sampleRate");
        String cutoffText = extractValue(input.toString(),
                "cutoffHz\\s*=\\s*([^\\s]+)", "cutoffHz");

        String trimmedSamples = samplesText.trim();
        if (trimmedSamples.isEmpty()) {
            throw new IllegalArgumentException("Samples must not be empty");
        }

        String[] parts = trimmedSamples.split(",");
        int[] samples = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            samples[i] = Integer.parseInt(parts[i].trim());
        }

        int sampleRate = Integer.parseInt(sampleRateText.trim());
        double cutoffHz = Double.parseDouble(cutoffText.trim());

        int[] result = new Solution().lowPassFilter(samples, sampleRate, cutoffHz);
        System.out.println(Arrays.toString(result));
    }

    private static String extractValue(String input, String regex, String name) {
        Matcher matcher = Pattern.compile(regex, Pattern.DOTALL).matcher(input);
        if (!matcher.find()) {
            throw new IllegalArgumentException("Missing input value: " + name);
        }
        return matcher.group(1);
    }

    public int[] lowPassFilter(int[] samples, int sampleRate, double cutoffHz) {

        if (samples == null || samples.length == 0) {
            throw new IllegalArgumentException("Samples must not be empty");
        }

        if (sampleRate <= 0 ||
                cutoffHz < 0 ||
                cutoffHz > sampleRate) {
            throw new IllegalArgumentException("Invalid parameters");
        }

        int n = samples.length;

        double[] real = new double[n];
        double[] imag = new double[n];

        for (int i = 0; i < n; i++) {
            real[i] = samples[i];
        }

        bluesteinTransform(real, imag, false);

        for (int k = 0; k < n; k++) {

            double frequency =
                    Math.min(k, n - k) * (double) sampleRate / n;

            if (frequency > cutoffHz) {
                real[k] = 0.0;
                imag[k] = 0.0;
            }
        }

        bluesteinTransform(real, imag, true);

        int[] result = new int[n];

        for (int i = 0; i < n; i++) {

            long value = Math.round(real[i]);

            result[i] = (int) Math.max(
                    -32768L,
                    Math.min(32767L, value)
            );
        }

        return result;
    }

    private void bluesteinTransform(
            double[] real,
            double[] imag,
            boolean inverse
    ) {

        int n = real.length;

        int m = 1;

        while (m < 2 * n - 1) {
            m <<= 1;
        }

        double[] aReal = new double[m];
        double[] aImag = new double[m];

        double[] bReal = new double[m];
        double[] bImag = new double[m];

        double sign = inverse ? 1.0 : -1.0;
        long modulus = 2L * n;

        for (int i = 0; i < n; i++) {

            long square = ((long) i * i) % modulus;

            double angle = sign * Math.PI * square / n;

            double cos = Math.cos(angle);
            double sin = Math.sin(angle);

            aReal[i] = real[i] * cos - imag[i] * sin;
            aImag[i] = real[i] * sin + imag[i] * cos;

            double bAngle = -angle;

            double bCos = Math.cos(bAngle);
            double bSin = Math.sin(bAngle);

            bReal[i] = bCos;
            bImag[i] = bSin;

            if (i != 0) {
                bReal[m - i] = bCos;
                bImag[m - i] = bSin;
            }
        }

        fftPowerOfTwo(aReal, aImag, false);
        fftPowerOfTwo(bReal, bImag, false);

        for (int i = 0; i < m; i++) {

            double r =
                    aReal[i] * bReal[i] -
                            aImag[i] * bImag[i];

            double im =
                    aReal[i] * bImag[i] +
                            aImag[i] * bReal[i];

            aReal[i] = r;
            aImag[i] = im;
        }

        fftPowerOfTwo(aReal, aImag, true);

        for (int k = 0; k < n; k++) {

            long square = ((long) k * k) % modulus;

            double angle = sign * Math.PI * square / n;

            double cos = Math.cos(angle);
            double sin = Math.sin(angle);

            double outReal =
                    aReal[k] * cos - aImag[k] * sin;

            double outImag =
                    aReal[k] * sin + aImag[k] * cos;

            if (inverse) {
                outReal /= n;
                outImag /= n;
            }

            real[k] = outReal;
            imag[k] = outImag;
        }
    }

    private void fftPowerOfTwo(
            double[] real,
            double[] imag,
            boolean inverse
    ) {

        int n = real.length;

        for (int i = 1, j = 0; i < n; i++) {

            int bit = n >>> 1;

            while ((j & bit) != 0) {
                j ^= bit;
                bit >>>= 1;
            }

            j ^= bit;

            if (i < j) {

                double temp = real[i];
                real[i] = real[j];
                real[j] = temp;

                temp = imag[i];
                imag[i] = imag[j];
                imag[j] = temp;
            }
        }

        for (int length = 2; length <= n; length <<= 1) {

            double angle =
                    2.0 * Math.PI / length *
                            (inverse ? 1.0 : -1.0);

            double wLenReal = Math.cos(angle);
            double wLenImag = Math.sin(angle);

            int half = length >>> 1;

            for (int start = 0; start < n; start += length) {

                double wReal = 1.0;
                double wImag = 0.0;

                for (int j = 0; j < half; j++) {

                    int even = start + j;
                    int odd = even + half;

                    double oddReal =
                            real[odd] * wReal -
                                    imag[odd] * wImag;

                    double oddImag =
                            real[odd] * wImag +
                                    imag[odd] * wReal;

                    double evenReal = real[even];
                    double evenImag = imag[even];

                    real[even] = evenReal + oddReal;
                    imag[even] = evenImag + oddImag;

                    real[odd] = evenReal - oddReal;
                    imag[odd] = evenImag - oddImag;

                    double nextWReal =
                            wReal * wLenReal -
                                    wImag * wLenImag;

                    wImag =
                            wReal * wLenImag +
                                    wImag * wLenReal;

                    wReal = nextWReal;
                }
            }
        }

        if (inverse) {

            for (int i = 0; i < n; i++) {
                real[i] /= n;
                imag[i] /= n;
            }
        }
    }
}