import jwt
from fastapi import Header, HTTPException, status

from app.config import settings


def verify_token(authorization: str = Header(default=None)) -> dict:
    """
    Validates the shared JWT (same secret as user/order service).
    Payment endpoints should only ever be called by order-service,
    which forwards the caller's bearer token.
    """
    if not authorization or not authorization.startswith("Bearer "):
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Missing or malformed Authorization header.",
        )

    token = authorization.split(" ", 1)[1]

    try:
        payload = jwt.decode(token, settings.jwt_secret, algorithms=["HS256"])
    except jwt.PyJWTError:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Invalid or expired token.",
        )

    return payload
