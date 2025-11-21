from django.db import models
from auth_app.models import User

class SOSEvent(models.Model):
    user = models.ForeignKey(User, on_delete=models.CASCADE)
    lat = models.FloatField()
    lng = models.FloatField()
    message = models.TextField()
    created_at = models.DateTimeField(auto_now_add=True)
