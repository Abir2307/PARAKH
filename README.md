Parakh: Rubber Inspection & Data CollectionParakh is an Android-based quality assurance and data collection application designed for the rubber industry. 
It allows users to capture images of rubber sheets (RSS grades), classify them, add remarks, and sync the data to a Supabase backend for training machine learning models or record-keeping.
Features
  •Image Capture: Integrated camera functionality to take high-quality photos of rubber samples.
  •Manual Grading: Support for industry-standard grading (RSS1, RSS2, RSS3, RSS4, RSS5, and Rejected).
  •Cloud Synchronization:◦Storage: Images are automatically uploaded to Supabase Storage.
  ◦Database: Inspection metadata (grade, remarks, image URL, and timestamps) is stored in a PostgreSQL database via Supabase Rest API.
  •User Management: Includes activities for Login, Signup, Forgot Password, and Account management.
  •Security: Features a PIN-based lock system (LockActivity, PinActivity, ResetPinActivity) to protect data integrity.
  •Reporting: A dedicated dashboard and reports section to view historical inspection data.
Tech Stack
  •Language: Java
  •Build System: Gradle (Targeting Java 21/Android SDK 34+)
  •Backend: Supabase (PostgreSQL + Storage)
  •Networking: OkHttp for API requests and image uploads.
  •UI Components: Android Jetpack / Material Design.
