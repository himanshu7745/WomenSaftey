from django.db import models
from auth_app.models import User

class Friend(models.Model):
    user = models.ForeignKey(User, on_delete=models.CASCADE)
    friend_phone = models.CharField(max_length=15)
    is_sos = models.BooleanField(default=False)
