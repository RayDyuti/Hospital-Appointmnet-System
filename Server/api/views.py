from rest_framework import viewsets, status, generics
from rest_framework.response import Response
from rest_framework.permissions import IsAuthenticated, AllowAny
from rest_framework.decorators import action
from rest_framework_simplejwt.views import TokenObtainPairView
from django.contrib.auth import get_user_model
from datetime import timedelta, date

from .models import Department, DoctorProfile, PatientProfile, Appointment, DoctorHoliday
from .serializers import (
    RegisterSerializer, DepartmentSerializer, DoctorProfileSerializer, 
    PatientProfileSerializer, AppointmentSerializer, DoctorHolidaySerializer
)

User = get_user_model()

class RegisterView(generics.CreateAPIView):
    queryset = User.objects.all()
    permission_classes = (AllowAny,)
    serializer_class = RegisterSerializer

class DepartmentViewSet(viewsets.ReadOnlyModelViewSet):
    queryset = Department.objects.all()
    serializer_class = DepartmentSerializer
    permission_classes = [AllowAny]

class DoctorViewSet(viewsets.ReadOnlyModelViewSet):
    queryset = DoctorProfile.objects.all()
    serializer_class = DoctorProfileSerializer
    permission_classes = [AllowAny]

    def get_queryset(self):
        queryset = DoctorProfile.objects.all()
        dept_id = self.request.query_params.get('department', None)
        if dept_id is not None:
            queryset = queryset.filter(department_id=dept_id)
        return queryset

    @action(detail=True, methods=['get'])
    def check_availability(self, request, pk=None):
        doctor = self.get_object()
        target_date_str = request.query_params.get('date')
        if not target_date_str:
            return Response({"error": "Date is required"}, status=status.HTTP_400_BAD_REQUEST)
        
        try:
            target_date = date.fromisoformat(target_date_str)
        except (ValueError, TypeError):
             return Response({"error": "Invalid date format. Use YYYY-MM-DD"}, status=status.HTTP_400_BAD_REQUEST)

        # check holiday
        if DoctorHoliday.objects.filter(doctor=doctor, date=target_date).exists():
             return Response({"available": False, "reason": "holiday"}, status=status.HTTP_200_OK)

        # check 10 patient limit
        count = Appointment.objects.filter(doctor=doctor, date=target_date).count()
        if count >= 10:
             return Response({"available": False, "reason": "full"}, status=status.HTTP_200_OK)
             
        return Response({"available": True}, status=status.HTTP_200_OK)

class AppointmentViewSet(viewsets.ModelViewSet):
    queryset = Appointment.objects.all()
    serializer_class = AppointmentSerializer
    permission_classes = [IsAuthenticated]

    def get_queryset(self):
        user = self.request.user
        if hasattr(user, 'patient_profile'):
            return Appointment.objects.filter(patient=user.patient_profile)
        elif hasattr(user, 'doctor_profile'):
            return Appointment.objects.filter(doctor=user.doctor_profile)
        return Appointment.objects.none()

    def create(self, request, *args, **kwargs):
        # Implement Booking rules here
        if not hasattr(request.user, 'patient_profile'):
            return Response({"error": "Only patients can book appointments."}, status=status.HTTP_403_FORBIDDEN)
            
        doctor_id = request.data.get('doctor')
        target_date_str = request.data.get('date')
        
        try:
            target_date = date.fromisoformat(target_date_str)
        except (ValueError, TypeError):
             return Response({"error": "Invalid date format. Use YYYY-MM-DD"}, status=status.HTTP_400_BAD_REQUEST)

        doctor = DoctorProfile.objects.get(id=doctor_id)

        # Check if doctor is on holiday
        if DoctorHoliday.objects.filter(doctor=doctor, date=target_date).exists():
            # Find next fallback
            next_date = self.find_next_available(doctor, target_date)
            return Response({
                "error": "Doctor is on holiday on this date.",
                "next_available": str(next_date)
            }, status=status.HTTP_406_NOT_ACCEPTABLE)

        # Check 10 patient limit
        current_bookings = Appointment.objects.filter(doctor=doctor, date=target_date).count()
        if current_bookings >= 10:
            next_date = self.find_next_available(doctor, target_date)
            return Response({
                "error": "Doctor is fully booked on this date.",
                "next_available": str(next_date)
            }, status=status.HTTP_406_NOT_ACCEPTABLE)

        # Proceed with booking
        appointment = Appointment.objects.create(
            patient=request.user.patient_profile,
            doctor=doctor,
            date=target_date
        )
        serializer = self.get_serializer(appointment)
        return Response(serializer.data, status=status.HTTP_201_CREATED)

    def find_next_available(self, doctor, start_date):
        check_date = start_date + timedelta(days=1)
        while True:
            # check holiday
            if not DoctorHoliday.objects.filter(doctor=doctor, date=check_date).exists():
                count = Appointment.objects.filter(doctor=doctor, date=check_date).count()
                if count < 10:
                    return check_date
            check_date += timedelta(days=1)


class DoctorHolidayViewSet(viewsets.ModelViewSet):
    queryset = DoctorHoliday.objects.all()
    serializer_class = DoctorHolidaySerializer
    permission_classes = [IsAuthenticated]

    def get_queryset(self):
        if hasattr(self.request.user, 'doctor_profile'):
            return DoctorHoliday.objects.filter(doctor=self.request.user.doctor_profile)
        return DoctorHoliday.objects.none()

    def create(self, request, *args, **kwargs):
        if not hasattr(request.user, 'doctor_profile'):
            return Response({"error": "Only doctors can request holidays."}, status=status.HTTP_403_FORBIDDEN)
            
        target_date_str = request.data.get('date')
        try:
            target_date = date.fromisoformat(target_date_str)
        except (ValueError, TypeError):
             return Response({"error": "Invalid date format."}, status=status.HTTP_400_BAD_REQUEST)

        doctor = request.user.doctor_profile
        dept = doctor.department

        # Rule: min 2 doctors per department must be present
        total_docs_in_dept = DoctorProfile.objects.filter(department=dept).count()
        
        # If there are already <= 2 doctors total, just reject the holiday as a strict rule,
        # OR you might relax it if total is strictly less than 2. Let's make it strict.
        if total_docs_in_dept <= 2:
            pass # We could enforce rejection, but realistically let's just do the math:
            # If total_docs == 2, and 1 takes holiday, remaining = 1. -> FAIL
        
        docs_on_holiday = DoctorHoliday.objects.filter(doctor__department=dept, date=target_date).count()
        
        remaining = total_docs_in_dept - docs_on_holiday
        
        # Check if taking this holiday drops remaining below 2
        # (Assuming the requester isn't already counted in docs_on_holiday)
        if (remaining - 1) < 2:
            return Response({
                "error": "Holiday request denied. At least 2 doctors must be present in the department."
            }, status=status.HTTP_406_NOT_ACCEPTABLE)

        holiday = DoctorHoliday.objects.create(doctor=doctor, date=target_date)
        serializer = self.get_serializer(holiday)
        return Response(serializer.data, status=status.HTTP_201_CREATED)
