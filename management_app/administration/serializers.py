from rest_framework import serializers
from . import models

class SystmSerializer(serializers.ModelSerializer):
    class Meta:
        model = models.Systm
        fields = ['pk', 'name', 'host', 'log_path', 'type']

# class SystmSerializer(serializers.Serializer):
#     pk = serializers.IntegerField(read_only=True)
#     name = serializers.CharField(required=True, allow_blank=False, max_length=200)
#     host = serializers.CharField(required=False, allow_blank=True, max_length=100)
#     log_path = serializers.CharField(required=False, allow_blank=True, max_length=1000)
#     type = serializers.ChoiceField(choices=models.Systm.SYSTM_TYPES)
#
#     def create(self, validated_data):
#         """
#         Create and return a new 'Systm' instance, given the validated data.
#         """
#         return models.Systm.objects.create(**validated_data)
#
#     def update(self, instance, validated_data):
#         """
#         Update and return an existing 'Systm' instance, given the validated data.
#         """
#         instance.pk = validated_data.get('pk', instance.pk)
#         instance.name = validated_data.get('name', instance.name)
#         instance.host = validated_data.get('host', instance.host)
#         instance.log_path = validated_data.get('log_path', instance.log_path)
#         instance.type = validated_data.get('type', instance.type)
#         instance.save()
#         return instance