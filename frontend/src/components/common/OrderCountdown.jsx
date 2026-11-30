import React, { useState, useEffect, useRef } from "react";
import { IconClock } from "./Icons.jsx";

export const resolveDeadlineMs = (source) => {
  if (!source) return null;
  if (source.expiredAtMs !== undefined && source.expiredAtMs !== null) {
    const ms = Number(source.expiredAtMs);
    if (!Number.isNaN(ms) && ms > 0) return ms;
  }
  if (source.expiredAt) {
    const parsed = Date.parse(source.expiredAt);
    if (!Number.isNaN(parsed) && parsed > 0) return parsed;
  }
  if (source.remainingSeconds !== undefined && source.remainingSeconds !== null) {
    const secs = Number(source.remainingSeconds);
    if (!Number.isNaN(secs)) return Date.now() + Math.max(0, secs) * 1000;
  }
  if (source.createdAt) {
    const created = Date.parse(source.createdAt);
    if (!Number.isNaN(created) && created > 0) return created + 5 * 60 * 1000;
  }
  return null;
};

export const formatCountdownText = (totalSeconds) => {
  const safe = Math.max(0, Math.floor(totalSeconds));
  const mins = Math.floor(safe / 60);
  const secs = safe % 60;
  return `${mins} phút ${secs} giây đơn sẽ bị hủy`;
};

export default function OrderCountdown({ deadlineMs, variant = "inline", onExpire }) {
  const [now, setNow] = useState(() => Date.now());
  const expiredNotifiedRef = useRef(false);

  useEffect(() => {
    expiredNotifiedRef.current = false;
    setNow(Date.now());
  }, [deadlineMs]);

  const remainingSeconds = deadlineMs ? Math.max(0, Math.floor((deadlineMs - now) / 1000)) : 0;

  useEffect(() => {
    if (!deadlineMs || remainingSeconds <= 0) return undefined;
    const timer = setInterval(() => {
      setNow(Date.now());
    }, 1000);
    return () => clearInterval(timer);
  }, [deadlineMs, remainingSeconds <= 0]);

  useEffect(() => {
    if (deadlineMs && remainingSeconds <= 0 && !expiredNotifiedRef.current) {
      expiredNotifiedRef.current = true;
      if (onExpire) onExpire();
    }
  }, [deadlineMs, remainingSeconds, onExpire]);

  if (!deadlineMs) return null;

  const isUrgent = remainingSeconds > 0 && remainingSeconds <= 60;
  const isExpired = remainingSeconds <= 0;

  if (variant === "banner") {
    return (
      <div
        className={`order-countdown-banner${isExpired ? " expired" : isUrgent ? " urgent" : ""}`}
        style={{ marginBottom: "16px" }}
      >
        <IconClock size={16} />
        <span>{isExpired ? "Đơn hàng đã hết hạn thanh toán" : formatCountdownText(remainingSeconds)}</span>
      </div>
    );
  }

  return (
    <span className={`order-countdown-inline${isUrgent ? " urgent" : ""}`}>
      <IconClock size={13} />
      <span>{isExpired ? "Đang hủy đơn..." : formatCountdownText(remainingSeconds)}</span>
    </span>
  );
}
