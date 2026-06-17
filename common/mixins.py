from django.shortcuts import get_object_or_404
from chats.models import ChatSession


class UserOwnedGetOrCreateMixin:
    """Mixin for RetrieveUpdateAPIView that get_or_creates a one-to-one user object.

    Subclass must set:
        user_owned_model  – the model class (e.g. UsageCounter)
    Optionally override:
        get_user_owned_defaults()  – return dict of defaults for get_or_create
    """
    user_owned_model = None

    def get_user_owned_defaults(self):
        return {}

    def get_object(self):
        obj, _created = self.user_owned_model.objects.get_or_create(
            user=self.request.user,
            defaults=self.get_user_owned_defaults(),
        )
        return obj


class UserOwnedQuerysetMixin:
    """Mixin that filters queryset to objects owned by the current user.

    Subclass must set:
        model  – the model class
        user_field  – the lookup path to the user FK (default: 'user')
    """
    model = None
    user_field = 'user'

    def get_queryset(self):
        return self.model.objects.filter(**{self.user_field: self.request.user})


class UserSessionMixin:
    """Mixin for views that need to look up a ChatSession by pk + current user."""

    def get_user_session(self, pk=None):
        session_pk = pk or self.kwargs.get('session_pk')
        return get_object_or_404(
            ChatSession,
            pk=session_pk,
            user=self.request.user,
        )
