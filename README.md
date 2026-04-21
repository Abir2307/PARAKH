Parakh: Rubber Inspection & Data Collection

Parakh is an Android-based quality assurance and data collection application designed for the rubber industry. It allows users to capture images of rubber sheets (RSS grades), classify them, add remarks, and sync the data to a Supabase backend for training machine learning models or record-keeping.

Features
Image Capture:
Capture high-quality images of rubber samples using the device camera.
Manual Grading:
Supports industry-standard grades including RSS1, RSS2, RSS3, RSS4, RSS5, and Rejected.
Cloud Synchronization:
Images are uploaded to Supabase Storage
Metadata (grade, remarks, image URL, timestamp) stored in PostgreSQL via Supabase REST API
User Management:
Login
Signup
Forgot Password
Account Management
Security:
PIN-based lock system
Activities: LockActivity, PinActivity, ResetPinActivity
Reporting:
Dashboard to view inspection history
Reports section for analysis of collected data
Tech Stack
Language: Java
Build System: Gradle (Java 21 / Android SDK 34+)
Backend: Supabase (PostgreSQL + Storage)
Networking: OkHttp (API requests + image upload)
UI: Android Jetpack, Material Design
