export function validateFullName(name) {
  const trimmed = (name || "").trim();
  if (!trimmed) {
    return "Vui lòng nhập họ và tên";
  }
  if (/\d/.test(trimmed)) {
    return "Họ và tên không được chứa chữ số (0-9)";
  }
  if (!/^[\p{L}\s]+$/u.test(trimmed)) {
    return "Họ và tên chỉ được chứa chữ cái và khoảng trắng";
  }
  return "";
}

export function validatePhone(phone, { required = false } = {}) {
  const trimmed = (phone || "").trim();
  if (!trimmed) {
    return required ? "Vui lòng nhập số điện thoại" : "";
  }
  if (!trimmed.startsWith("0")) {
    return "Số điện thoại phải bắt đầu bằng số 0";
  }
  if (!/^0\d{9,10}$/.test(trimmed)) {
    return "Số điện thoại phải bắt đầu bằng 0 và gồm 10-11 chữ số";
  }
  return "";
}

export function validateLoginIdentifier(identifier) {
  const trimmed = (identifier || "").trim();
  if (!trimmed) {
    return "Vui lòng nhập tài khoản";
  }

  const looksLikePhone = /^[+\d][\d\s().-]*$/.test(trimmed) && !trimmed.includes("@");
  if (looksLikePhone) {
    if (!trimmed.startsWith("0")) {
      return "Số điện thoại phải bắt đầu bằng số 0";
    }
    if (!/^0\d{9,10}$/.test(trimmed)) {
      return "Số điện thoại phải bắt đầu bằng 0 và gồm 10-11 chữ số";
    }
  }

  return "";
}
