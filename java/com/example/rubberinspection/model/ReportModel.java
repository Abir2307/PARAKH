package com.example.rubberinspection.model;

public class ReportModel {
    private String reportId;
    private String imagePath;
    private String date;
    private String time;
    private String status;
    private long timestamp;

    public ReportModel(String reportId, String imagePath,
                       String date, String time, String status, long timestamp) {
        this.reportId = reportId;
        this.imagePath = imagePath;
        this.date = date;
        this.time = time;
        this.status = status;
        this.timestamp = timestamp;
    }

    public String getReportId() { return reportId; }
    public String getImagePath() { return imagePath; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getStatus() { return status; }
    public long getTimestamp() { return timestamp; }
}