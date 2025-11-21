from rest_framework import serializers
from .models import FakeCallSetting

class FakeCallSettingSerializer(serializers.ModelSerializer):
    class Meta:
        model = FakeCallSetting
        fields = ['caller_name', 'caller_number', 'timer_seconds']
