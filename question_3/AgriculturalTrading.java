public class AgriculturalTrading {
    public int maxProfit(int maxTrades, int[] dailyPrices) {
        if (dailyPrices == null || dailyPrices.length <= 1 || maxTrades <= 0) {
            return 0;
        }

        int n = dailyPrices.length;

        if (maxTrades >= n / 2) {
            int maxProfit = 0;
            for (int i = 1; i < n; i++) {
                if (dailyPrices[i] > dailyPrices[i - 1]) {
                    maxProfit += dailyPrices[i] - dailyPrices[i - 1];
                }
            }
            return maxProfit;
        }

        int[][] dp = new int[maxTrades + 1][n];

        for (int i = 1; i <= maxTrades; i++) {
            int maxDiff = -dailyPrices[0];
            for (int j = 1; j < n; j++) {
                dp[i][j] = Math.max(dp[i][j - 1], dailyPrices[j] + maxDiff);
                maxDiff = Math.max(maxDiff, dp[i - 1][j] - dailyPrices[j]);
            }
        }

        return dp[maxTrades][n - 1];
    }

    public static void main(String[] args) {
        AgriculturalTrading trading = new AgriculturalTrading();
        int maxTrades1 = 2;
        int[] dailyPrices1 = {2000, 4000, 1000};
        System.out.println(trading.maxProfit(maxTrades1, dailyPrices1));
    }
}
