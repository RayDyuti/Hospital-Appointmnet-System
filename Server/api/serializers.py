from rest_framework import serializers
from django.contrib.auth import get_user_model
from .models import Department, DoctorProfile, PatientProfile, Appointment, DoctorHoliday

User = get_user_model()

class UserSerializer(serializers.ModelSerializer):
    class Meta:
        model = User
        fields = ['id', 'username', 'email', 'first_name', 'last_name']

class DepartmentSerializer(serializers.ModelSerializer):
    class Meta:
        model = Department
        fields = '__all__'

class DoctorProfileSerializer(serializers.ModelSerializer):
    user = UserSerializer(read_only=True)
    department_name = serializers.CharField(source='department.name', read_only=True)

    class Meta:
        model = DoctorProfile
        fields = '__all__'

class PatientProfileSerializer(serializers.ModelSerializer):
    user = UserSerializer(read_only=True)

    class Meta:
        model = PatientProfile
        fields = '__all__'

class AppointmentSerializer(serializers.ModelSerializer):
    doctor_name = serializers.CharField(source='doctor.user.get_full_name', read_only=True)
    patient_name = serializers.CharField(source='patient.user.get_full_name', read_only=True)
    
    class Meta:
        model = Appointment
        fields = '__all__'

class DoctorHolidaySerializer(serializers.ModelSerializer):
    class Meta:
        model = DoctorHoliday
        fields = '__all__'

# Registration Serializer
class RegisterSerializer(serializers.ModelSerializer):
    password = serializers.CharField(write_only=True)
    role = serializers.ChoiceField(choices=['patient', 'doctor'], write_only=True)
    department_id = serializers.IntegerField(required=False, write_only=True)
    visit_fee = serializers.DecimalField(max_digits=10, decimal_places=2, required=False, write_only=True)

    class Meta:
        model = User
        fields = ['username', 'password', 'email', 'first_name', 'last_name', 'role', 'department_id', 'visit_fee']

    def create(self, validated_data):
        role = validated_data.pop('role')
        department_id = validated_data.pop('department_id', None)
        visit_fee = validated_data.pop('visit_fee', 0.0)

        user = User.objects.create_user(
            username=validated_data['username'],
            email=validated_data.get('email', ''),
            password=validated_data['password'],
            first_name=validated_data.get('first_name', ''),
            last_name=validated_data.get('last_name', '')
        )

        if role == 'doctor':
            # Create doctor profile
            DoctorProfile.objects.create(
                user=user,
                department_id=department_id,
                visit_fee=visit_fee
            )
        else:
            # Create patient profile
            PatientProfile.objects.create(user=user)

        return user
