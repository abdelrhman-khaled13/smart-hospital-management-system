package domain.clinical;

/**
 * Simple vitals object (part of consultation).
 */
public class VitalsSigns {
    private double temperature;
    private String bloodPressure;
    private int pulse;
    private double weight;

    public VitalsSigns() {}

    public VitalsSigns(double temperature, String bloodPressure, int pulse, double weight) {
        this.temperature = temperature;
        this.bloodPressure = bloodPressure;
        this.pulse = pulse;
        this.weight = weight;
    }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }

    public String getBloodPressure() { return bloodPressure; }
    public void setBloodPressure(String bloodPressure) { this.bloodPressure = bloodPressure; }

    public int getPulse() { return pulse; }
    public void setPulse(int pulse) { this.pulse = pulse; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
}
