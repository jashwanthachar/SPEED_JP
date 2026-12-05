const API_BASE_URL = "http://localhost:8081";

async function request(path, options = {}) {
  let response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      ...options,
      headers: {
        ...(options.body ? { "Content-Type": "application/json" } : {}),
        ...options.headers,
      },
    });
  } catch {
    throw new Error("Could not reach the SPEED API. Confirm the backend is running at localhost:8081.");
  }

  const contentType = response.headers.get("content-type") ?? "";
  let payload = null;
  if (response.status !== 204) {
    const raw = await response.text();
    if (raw) {
      if (contentType.includes("application/json")) {
        try { payload = JSON.parse(raw); } catch { payload = raw; }
      } else {
        payload = raw;
      }
    }
  }

  if (!response.ok) {
    const serverMessage = typeof payload === "string"
      ? payload
      : payload?.message ?? payload?.detail ?? payload?.error;
    const statusMessage = {
      400: "Some student details are invalid. Check the form and try again.",
      404: "That student profile could not be found.",
      409: "That email address is already in use.",
      500: "The server could not complete the request. Check the backend and database connection.",
    }[response.status] ?? `The request failed (HTTP ${response.status}).`;
    throw new Error(serverMessage || statusMessage);
  }
  return payload;
}

export const studentApi = {
  health: () => request("/api/health"),
  list: () => request("/api/students"),
  get: (studentId) => request(`/api/students/${encodeURIComponent(studentId)}`),
  create: (student) => request("/api/students", { method: "POST", body: JSON.stringify(student) }),
  update: (studentId, student) => request(`/api/students/${encodeURIComponent(studentId)}`, {
    method: "PUT",
    body: JSON.stringify(student),
  }),
};

export const taskApi = {
  list: (studentId) => request(`/api/students/${encodeURIComponent(studentId)}/tasks`),
  create: (studentId, task) => request(`/api/students/${encodeURIComponent(studentId)}/tasks`, {
    method: "POST",
    body: JSON.stringify(task),
  }),
  update: (studentId, taskId, task) => request(`/api/students/${encodeURIComponent(studentId)}/tasks/${encodeURIComponent(taskId)}`, {
    method: "PUT",
    body: JSON.stringify(task),
  }),
  complete: (studentId, taskId) => request(`/api/students/${encodeURIComponent(studentId)}/tasks/${encodeURIComponent(taskId)}/complete`, {
    method: "PATCH",
  }),
  delete: (studentId, taskId) => request(`/api/students/${encodeURIComponent(studentId)}/tasks/${encodeURIComponent(taskId)}`, {
    method: "DELETE",
  }),
};

export const analyticsApi = {
  overview: () => request("/api/analytics/overview"),
};
