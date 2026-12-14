package lk.ijse.evon.evonrestaurentmanagementsystem.model;

public class Employee {

    private int employeeId;
    private String name;
    private String contactNo;
    private String address;
    private String jobTitle;
    private String status;

    public Employee() {
    }

    public Employee(int employeeId, String name, String contactNo, String address, String jobTitle, String status) {
        this.employeeId = employeeId;
        this.name = name;
        this.contactNo = contactNo;
        this.address = address;
        this.jobTitle = jobTitle;
        this.status = status;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContactNo() {
        return contactNo;
    }

    public void setContactNo(String contactNo) {
        this.contactNo = contactNo;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return name;   // used by ComboBox
    }
}
