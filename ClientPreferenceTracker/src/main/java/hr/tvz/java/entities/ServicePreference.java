package hr.tvz.java.entities;

/**
 * Implementacija PreferenceType za usluge.
 */
public final class ServicePreference implements PreferenceType {
        private final Long serviceId;
        private final String serviceName;
        private final String category;

        public ServicePreference(Long serviceId, String serviceName, String category) {
            this.serviceId = serviceId;
            this.serviceName = serviceName;
            this.category = category;
        }

        @Override
        public String getTypeName() {
            return "SERVICE";
        }

        @Override
        public Long getItemId() {
            return serviceId;
        }

        @Override
        public String getItemDescription() {
            return String.format("%s (Category: %s)", serviceName, category);
        }
}
