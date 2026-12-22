package v2.contexts;

public class RunConfig {

    private final Integer advantageThreshold;

    private final Integer maxDepth;

    public Integer getAdvantageThreshold() {
        return advantageThreshold;
    }

    public RunConfig(Integer advantageThreshold, Integer maxDepth) {
        this.advantageThreshold = advantageThreshold;
        this.maxDepth = maxDepth;
    }

    public Integer getMaxDepth() {
        return maxDepth;
    }

    public static class RunConfigBuilder {
        private Integer advantageThreshold;
        private Integer maxDepth;

        public RunConfigBuilder setAdvantageThreshold(Integer advantageThreshold) {
            this.advantageThreshold = advantageThreshold;
            return this;
        }

        public RunConfigBuilder setMaxDepth(Integer maxDepth) {
            this.maxDepth = maxDepth;
            return this;
        }

        public RunConfig createRunConfig() {
            return new RunConfig(advantageThreshold, maxDepth);
        }
    }
}
