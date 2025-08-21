package model;

public class Settings {
    private String companyName;
    private String companyAddress;
    private String companyPhone;
    private double defaultTaxPercent;
    private double defaultDiscount;
    private boolean darkMode;

    public Settings(String companyName, String companyAddress, String companyPhone,
                    double defaultTaxPercent, double defaultDiscount, boolean darkMode) {
        this.companyName = companyName;
        this.companyAddress = companyAddress;
        this.companyPhone = companyPhone;
        this.defaultTaxPercent = defaultTaxPercent;
        this.defaultDiscount = defaultDiscount;
        this.darkMode = darkMode;
    }

    public String getCompanyName() { return companyName; }
    public String getCompanyAddress() { return companyAddress; }
    public String getCompanyPhone() { return companyPhone; }
    public double getDefaultTaxPercent() { return defaultTaxPercent; }
    public double getDefaultDiscount() { return defaultDiscount; }
    public boolean isDarkMode() { return darkMode; }

    public void setCompanyName(String v) { companyName = v; }
    public void setCompanyAddress(String v) { companyAddress = v; }
    public void setCompanyPhone(String v) { companyPhone = v; }
    public void setDefaultTaxPercent(double v) { defaultTaxPercent = v; }
    public void setDefaultDiscount(double v) { defaultDiscount = v; }
    public void setDarkMode(boolean v) { darkMode = v; }
}
