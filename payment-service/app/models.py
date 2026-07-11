from datetime import datetime
from sqlalchemy import Column, BigInteger, String, Numeric, DateTime
from app.database import Base


class Payment(Base):
    __tablename__ = "payments"

    id = Column(BigInteger, primary_key=True, index=True, autoincrement=True)
    order_reference = Column(String(100), unique=True, nullable=False, index=True)
    amount = Column(Numeric(10, 2), nullable=False)
    status = Column(String(50), nullable=False)          # SUCCESS | FAILED
    failure_reason = Column(String(255), nullable=True)
    processed_at = Column(DateTime, default=datetime.utcnow, nullable=False)
