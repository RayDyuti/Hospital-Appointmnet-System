from django.contrib import admin
from django.contrib.auth.admin import UserAdmin
from .models import User, Department, DoctorProfile, PatientProfile, Appointment, DoctorHoliday

admin.site.register(User, UserAdmin)
admin.site.register(Department)
admin.site.register(DoctorProfile)
admin.site.register(PatientProfile)

@admin.register(Appointment)
class AppointmentAdmin(admin.ModelAdmin):
    list_display = ('id', 'patient', 'doctor', 'date', 'status')
    list_filter = ('status', 'date')

@admin.register(DoctorHoliday)
class DoctorHolidayAdmin(admin.ModelAdmin):
    list_display = ('doctor', 'date')
