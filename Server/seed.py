import os
import django

os.environ.setdefault('DJANGO_SETTINGS_MODULE', 'config.settings')
django.setup()

from api.models import User, Department

# Create superuser
if not User.objects.filter(username='admin').exists():
    User.objects.create_superuser('admin', 'admin@example.com', 'adminpass')
    print("Superuser created successfully.")

# Seed 10 Departments
departments = [
    'Orthopedics', 'Dental', 'Gynecology', 'Cardiology', 
    'Dermatology', 'Neurology', 'Pediatrics', 'ENT', 
    'Psychiatry', 'General Medicine'
]

for dept in departments:
    Department.objects.get_or_create(name=dept)
    
print("10 Departments seeded successfully.")
