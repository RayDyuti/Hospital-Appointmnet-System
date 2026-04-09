# Medical Appointment System

A comprehensive medical appointment booking system consisting of a Django-based backend server and an Android client application.

## Project Structure

- **Server/**: Django REST Framework backend.
- **app/**: Android application source code.

## Getting Started

### Prerequisites

- Python 3.x
- Android Studio
- JDK 11 or higher

### Backend Setup (Server)

1. Navigate to the `Server` directory:
   ```bash
   cd Server
   ```
2. Create and activate a virtual environment:
   ```bash
   python -m venv venv
   source venv/bin/activate  # On Windows: venv\Scripts\activate
   ```
3. Install dependencies:
   ```bash
   pip install -r requirements.txt
   ```
4. Configure environment variables (see `.env.example`):
   ```bash
   cp .env.example .env
   ```
5. Run migrations:
   ```bash
   python manage.py migrate
   ```
6. Start the development server:
   ```bash
   python manage.py runserver
   ```

### Android App Setup (app)

1. Open the project in Android Studio.
2. Ensure the `ApiService` or `RetrofitClient` points to your backend's IP address (e.g., `http://10.0.2.2:8000` for Android Emulator).
3. Build and run the app on an emulator or physical device.

## Features

- User Authentication (Patient/Doctor)
- Browse Doctors by Department
- Book Appointments
- Appointment Management

## Technologies Used

- **Backend**: Django, Django REST Framework, JWT Authentication
- **Frontend**: Android (Java/XML), Retrofit, OkHttp
- **Database**: SQLite (Development)

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
