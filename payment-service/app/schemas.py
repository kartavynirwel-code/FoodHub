from datetime import datetime
from decimal import Decimal
from pydantic import BaseModel, Field


class PaymentRequest(BaseModel):
    order_reference: str = Field(..., description="Unique order reference (order ID)")
    amount: Decimal = Field(..., gt=0, description="Amount to charge")


class PaymentResponse(BaseModel):
    id: int
    order_reference: str
    amount: Decimal
    status: str           # SUCCESS | FAILED
    failure_reason: str | None = None
    processed_at: datetime

    class Config:
        from_attributes = True
