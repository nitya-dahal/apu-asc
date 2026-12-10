package model;

public class ServicePricing {

    private double normalServicePrice;
    private double majorServicePrice;

    public ServicePricing(double normalServicePrice, double majorServicePrice) {
        this.normalServicePrice = normalServicePrice;
        this.majorServicePrice = majorServicePrice;
    }

    public double getNormalServicePrice() {
        return normalServicePrice;
    }

    public double getMajorServicePrice() {
        return majorServicePrice;
    }

    public void setNormalServicePrice(double normalServicePrice) {
        this.normalServicePrice = normalServicePrice;
    }

    public void setMajorServicePrice(double majorServicePrice) {
        this.majorServicePrice = majorServicePrice;
    }

    public double getPriceByServiceType(String serviceType) {
        if (serviceType.equalsIgnoreCase("Normal Service")) {
            return normalServicePrice;
        } else if (serviceType.equalsIgnoreCase("Major Service")) {
            return majorServicePrice;
        }
        return 0.0;
    }

    public String toFileString() {
        return normalServicePrice + "|" + majorServicePrice;
    }

    @Override
    public String toString() {
        return "Normal Service: RM" + normalServicePrice +
               " | Major Service: RM" + majorServicePrice;
    }
}