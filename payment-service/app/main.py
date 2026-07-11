import random
import logging
from datetime import datetime

from fastapi import FastAPI, Depends, HTTPException, status
from sqlalchemy.orm import Session
from sqlalchemy.exc import IntegrityError

from app.auth import verify_token
from app.config import settings
from app.database import engine, get_db, Base
from app.models import Payment
from app.schemas import PaymentRequest, PaymentResponse

# ── App setup ─────────────────────────────────────────────
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger("payment-service")

app = FastAPI(
    title="FoodHub — Payment Service",
    description="Simulates a payment gateway for FoodHub orders.",
    version="1.0.0",
)

# Create tables if they don't exist (init.sql handles schema in production)
Base.metadata.create_all(bind=engine)


# ── Health ─────────────────────────────────────────────────
@app.get("/health", tags=["Health"])
def health():
    return {"status": "UP", "service": "payment-service"}


# ── POST /payments/process ─────────────────────────────────
@app.post(
    "/payments/process",
    response_model=PaymentResponse,
    status_code=status.HTTP_200_OK,
    tags=["Payments"],
)
def process_payment(
    request: PaymentRequest,
    db: Session = Depends(get_db),
    _claims: dict = Depends(verify_token),
):
    logger.info(
        "Processing payment | ref=%s amount=%.2f",
        request.order_reference,
        request.amount,
    )

    # Simulate success/failure based on configurable rate
    success = random.random() < settings.payment_success_rate
    pay_status = "SUCCESS" if success else "FAILED"
    failure_reason = None if success else "Simulated payment gateway declined the transaction."

    payment = Payment(
        order_reference=request.order_reference,
        amount=request.amount,
        status=pay_status,
        failure_reason=failure_reason,
        processed_at=datetime.utcnow(),
    )

    try:
        db.add(payment)
        db.commit()
        db.refresh(payment)
    except IntegrityError:
        db.rollback()
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail=f"Payment for order reference '{request.order_reference}' already exists.",
        )

    logger.info("Payment result | ref=%s status=%s", request.order_reference, pay_status)
    return payment


# ── GET /payments/{order_reference} ───────────────────────
@app.get(
    "/payments/{order_reference}",
    response_model=PaymentResponse,
    tags=["Payments"],
)
def get_payment(
    order_reference: str,
    db: Session = Depends(get_db),
    _claims: dict = Depends(verify_token),
):
    payment = (
        db.query(Payment)
        .filter(Payment.order_reference == order_reference)
        .first()
    )
    if not payment:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"Payment for order reference '{order_reference}' not found.",
        )
    return payment


# ── Entry point ────────────────────────────────────────────
if __name__ == "__main__":
    import uvicorn
    uvicorn.run("app.main:app", host="0.0.0.0", port=settings.server_port, reload=False)
