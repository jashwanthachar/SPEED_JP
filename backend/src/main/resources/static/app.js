import { analyticsApi, studentApi, taskApi } from "./api.js";

const elements = Object.fromEntries([
  "studentRows", "studentSearch", "resultCount", "footerCount", "totalStudents", "branchCount", "yearCount",
  "apiStatus", "apiStatusFoot", "connectionDot", "connectionTitle", "connectionSubtitle", "navStudentCount",
  "pageError", "notice", "refreshButton", "addStudentButton", "studentDialog", "dialogTitle", "dialogEyebrow",
  "profileView", "studentForm", "dialogLoading", "profileActions", "formError", "saveStudentButton",
  "editFromProfileButton", "closeDialogButton", "cancelFormButton", "menuButton", "sidebar", "sidebarScrim",
  "breadcrumbCurrent", "emailHint",
  "navTaskCount", "taskStudentSelect", "taskRows", "taskResultCount", "taskFooter", "taskListTitle",
  "addTaskButton", "refreshTasksButton", "taskDialog", "taskDialogTitle", "taskDialogEyebrow", "taskForm",
  "taskCompletedField", "taskFormError", "saveTaskButton", "closeTaskDialogButton", "cancelTaskButton",
  "refreshAnalyticsButton", "analyticsState", "analyticsContent", "analyticsStudents", "analyticsTasks",
  "analyticsCompleted", "analyticsPending", "analyticsPercentage", "branchChart", "yearChart", "progressRows",
].map((id) => [id, document.getElementById(id)]));

let students = [];
let tasks = [];
let selectedTaskStudentId = "";
let editingTaskId = null;
let currentProfile = null;
let dialogMode = "view";
let analyticsLoaded = false;

function escapeHtml(value) {
  return String(value ?? "").replace(/[&<>"']/g, (char) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;",
  })[char]);
}

function initials(name) {
  return String(name ?? "?").trim().split(/\s+/).slice(0, 2).map((part) => part[0] ?? "").join("").toUpperCase();
}

function colorFor(name) {
  const palette = ["blue", "violet", "green", "amber", "rose", "cyan"];
  const score = [...String(name ?? "")].reduce((sum, char) => sum + char.charCodeAt(0), 0);
  return palette[score % palette.length];
}

function renderStats() {
  const branches = new Set(students.map((student) => student.branch).filter(Boolean));
  const years = new Set(students.map((student) => student.academicYear).filter((year) => year != null));
  elements.totalStudents.textContent = String(students.length);
  elements.branchCount.textContent = String(branches.size);
  elements.yearCount.textContent = String(years.size);
  elements.navStudentCount.textContent = String(students.length);
}

function renderDistribution(container, entries) {
  if (!entries.length) {
    container.innerHTML = '<div class="analytics-empty">No student records to chart yet.</div>';
    return;
  }
  const max = Math.max(1, ...entries.map((entry) => Number(entry.studentCount) || 0));
  container.innerHTML = entries.map((entry) => {
    const value = Number(entry.studentCount) || 0;
    return `<div class="chart-row"><div class="chart-label"><span>${escapeHtml(entry.label)}</span><strong>${value}</strong></div><div class="chart-track"><span style="width:${Math.max(0, value / max * 100)}%"></span></div></div>`;
  }).join("");
}

function renderAnalytics(data) {
  elements.analyticsStudents.textContent = String(data.totalStudents ?? 0);
  elements.analyticsTasks.textContent = String(data.totalTasks ?? 0);
  elements.analyticsCompleted.textContent = String(data.completedTasks ?? 0);
  elements.analyticsPending.textContent = String(data.pendingTasks ?? 0);
  elements.analyticsPercentage.textContent = `${Number(data.completionPercentage ?? 0).toFixed(1)}%`;
  renderDistribution(elements.branchChart, data.branchDistribution ?? []);
  renderDistribution(elements.yearChart, data.academicYearDistribution ?? []);
  const progress = data.studentTaskProgress ?? [];
  elements.progressRows.innerHTML = progress.length ? progress.map((student) => `
    <tr><td><div class="progress-student"><strong>${escapeHtml(student.studentName)}</strong><small>#${escapeHtml(student.studentId)}</small></div></td>
      <td>${Number(student.totalTasks) || 0}</td><td>${Number(student.completedTasks) || 0}</td><td>${Number(student.pendingTasks) || 0}</td></tr>`).join("")
    : '<tr><td colspan="4"><div class="analytics-empty">No students yet. Add students to see task progress.</div></td></tr>';
  elements.analyticsState.hidden = true;
  elements.analyticsContent.hidden = false;
  analyticsLoaded = true;
}

async function loadAnalytics() {
  elements.refreshAnalyticsButton.disabled = true;
  elements.analyticsState.className = "analytics-state";
  elements.analyticsState.innerHTML = '<span class="spinner"></span>Loading analytics…';
  elements.analyticsState.hidden = false;
  if (!analyticsLoaded) elements.analyticsContent.hidden = true;
  try {
    const result = await analyticsApi.overview();
    if (!result || typeof result !== "object") throw new Error("The analytics API returned an unexpected response.");
    renderAnalytics(result);
  } catch (error) {
    elements.analyticsState.className = "analytics-state analytics-state-error";
    elements.analyticsState.innerHTML = `<strong>Analytics could not be loaded</strong><span>${escapeHtml(error.message)}</span>`;
  } finally {
    elements.refreshAnalyticsButton.disabled = false;
  }
}

function populateTaskStudents() {
  const previousValue = selectedTaskStudentId;
  elements.taskStudentSelect.innerHTML = '<option value="">Select a student to view tasks</option>'
    + students.map((student) => `<option value="${escapeHtml(student.studentId)}">${escapeHtml(student.name)} · #${escapeHtml(student.studentId)}</option>`).join("");
  if (students.some((student) => String(student.studentId) === previousValue)) {
    elements.taskStudentSelect.value = previousValue;
  } else {
    selectedTaskStudentId = "";
  }
  const hasStudent = Boolean(selectedTaskStudentId);
  elements.addTaskButton.disabled = !hasStudent;
  elements.refreshTasksButton.disabled = !hasStudent;
  loadTasks();
}

function filteredStudents() {
  const query = elements.studentSearch.value.trim().toLocaleLowerCase();
  if (!query) return students;
  return students.filter((student) => `${student.name ?? ""} ${student.email ?? ""}`.toLocaleLowerCase().includes(query));
}

function renderStudents() {
  const visible = filteredStudents();
  elements.resultCount.textContent = `${visible.length} ${visible.length === 1 ? "student" : "students"}`;
  elements.footerCount.textContent = visible.length === students.length
    ? `Showing ${students.length} student ${students.length === 1 ? "record" : "records"}`
    : `Showing ${visible.length} of ${students.length} students`;

  if (!visible.length) {
    const searching = elements.studentSearch.value.trim().length > 0;
    elements.studentRows.innerHTML = `<tr><td colspan="5"><div class="empty-state"><div class="empty-icon">${searching ? "⌕" : "♧"}</div><strong>${searching ? "No matches found" : "No student profiles yet"}</strong><span>${searching ? "Try a different name or email." : "Add a student to start building your directory."}</span>${searching ? "" : '<button class="button button-primary empty-add" type="button" data-action="add">＋ Add first student</button>'}</div></td></tr>`;
    return;
  }

  elements.studentRows.innerHTML = visible.map((student) => `
    <tr>
      <td><div class="student-cell"><span class="avatar avatar-${colorFor(student.name)}">${escapeHtml(initials(student.name))}</span><span class="student-name-wrap"><strong>${escapeHtml(student.name)}</strong><small>${escapeHtml(student.email ?? "")}</small></span></div></td>
      <td><span class="id-label">#${escapeHtml(student.studentId)}</span></td>
      <td><span class="branch-pill branch-${escapeHtml(String(student.branch ?? "").toLowerCase())}">${escapeHtml(student.branch ?? "—")}</span></td>
      <td><span class="year-label">Year ${escapeHtml(student.academicYear ?? "—")}</span></td>
      <td><div class="row-actions"><button class="text-action" type="button" data-action="view" data-id="${escapeHtml(student.studentId)}">View</button><button class="more-button" type="button" data-action="edit" data-id="${escapeHtml(student.studentId)}" aria-label="Edit ${escapeHtml(student.name)}">···</button></div></td>
    </tr>`).join("");
}

function renderTasks() {
  elements.navTaskCount.textContent = selectedTaskStudentId ? String(tasks.length) : "—";
  if (!selectedTaskStudentId) {
    elements.taskListTitle.textContent = "Tasks";
    elements.taskResultCount.textContent = "Choose a student";
    elements.taskFooter.textContent = "Tasks are stored with the selected student.";
    elements.taskRows.innerHTML = '<div class="task-empty"><span class="task-empty-icon">✓</span><strong>Select a student</strong><span>Choose a student above to load their task list.</span></div>';
    return;
  }

  const selectedStudent = students.find((student) => String(student.studentId) === selectedTaskStudentId);
  elements.taskListTitle.textContent = `${selectedStudent?.name ?? "Student"} tasks`;
  elements.taskResultCount.textContent = `${tasks.length} ${tasks.length === 1 ? "task" : "tasks"}`;
  elements.taskFooter.textContent = tasks.length ? `Showing tasks for ${selectedStudent?.name ?? "the selected student"}.` : "No task records for this student yet.";
  if (!tasks.length) {
    elements.taskRows.innerHTML = '<div class="task-empty"><span class="task-empty-icon">✓</span><strong>No tasks yet</strong><span>Add a task to start tracking this student’s work.</span><button class="button button-primary empty-add" type="button" data-task-action="add">＋ Add first task</button></div>';
    return;
  }

  elements.taskRows.innerHTML = tasks.map((task) => `
    <article class="task-item ${task.completed ? "task-completed" : ""}">
      <span class="task-state-icon" aria-label="${task.completed ? "Completed" : "Incomplete"}">${task.completed ? "✓" : "○"}</span>
      <div class="task-copy"><strong>${escapeHtml(task.title)}</strong><span>Task #${escapeHtml(task.taskId)} · ${task.completed ? "Completed" : "In progress"}</span></div>
      <div class="task-actions">
        ${task.completed ? '<span class="task-done-label">Done</span>' : `<button class="task-action task-complete-action" type="button" data-task-action="complete" data-task-id="${escapeHtml(task.taskId)}">Complete</button>`}
        <button class="task-action" type="button" data-task-action="edit" data-task-id="${escapeHtml(task.taskId)}">Edit</button>
        <button class="task-action task-delete-action" type="button" data-task-action="delete" data-task-id="${escapeHtml(task.taskId)}">Delete</button>
      </div>
    </article>`).join("");
}

async function loadTasks() {
  const studentId = selectedTaskStudentId;
  elements.addTaskButton.disabled = !studentId;
  elements.refreshTasksButton.disabled = !studentId;
  if (!studentId) {
    tasks = [];
    renderTasks();
    return false;
  }

  elements.taskRows.innerHTML = '<div class="task-loading"><span class="spinner"></span>Loading tasks…</div>';
  elements.taskResultCount.textContent = "Loading…";
  elements.taskFooter.textContent = "Loading tasks from SPEED API";
  try {
    const result = await taskApi.list(studentId);
    if (!Array.isArray(result)) throw new Error("The task API returned an unexpected response.");
    if (studentId !== selectedTaskStudentId) return false;
    tasks = result;
    renderTasks();
    loadAnalytics();
    return true;
  } catch (error) {
    if (studentId !== selectedTaskStudentId) return false;
    tasks = [];
    elements.navTaskCount.textContent = "—";
    elements.taskResultCount.textContent = "Unavailable";
    elements.taskFooter.textContent = "Task records could not be loaded.";
    elements.taskRows.innerHTML = `<div class="task-empty task-error"><span class="task-empty-icon">!</span><strong>Tasks could not be loaded</strong><span>${escapeHtml(error.message)}</span><button class="button button-outline retry-button" type="button" data-task-action="refresh">Try again</button></div>`;
    return false;
  }
}

function showTaskDialog(mode, task = null) {
  editingTaskId = mode === "edit" ? task.taskId : null;
  elements.taskForm.reset();
  elements.taskFormError.hidden = true;
  elements.taskDialogTitle.textContent = mode === "edit" ? "Edit task" : "Add task";
  elements.taskDialogEyebrow.textContent = mode === "edit" ? "UPDATE TASK" : "NEW TASK";
  elements.taskCompletedField.hidden = mode !== "edit";
  if (task) {
    elements.taskForm.elements.title.value = task.title;
    elements.taskForm.elements.completed.checked = Boolean(task.completed);
  }
  elements.saveTaskButton.textContent = mode === "edit" ? "Save changes" : "Add task";
  elements.taskDialog.showModal();
  elements.taskForm.elements.title.focus();
}

function closeTaskDialog() {
  elements.taskDialog.close();
}

function showNotice(message, type = "success") {
  elements.notice.className = `notice notice-${type}`;
  elements.notice.textContent = message;
  elements.notice.hidden = false;
  window.clearTimeout(showNotice.timeout);
  showNotice.timeout = window.setTimeout(() => { elements.notice.hidden = true; }, 5000);
}

function setApiStatus(healthy, message = "") {
  elements.apiStatus.textContent = healthy ? "Online" : "Offline";
  elements.apiStatus.className = `stat-value status-value ${healthy ? "text-green" : "text-red"}`;
  elements.apiStatusFoot.textContent = healthy ? "Connected to local service" : (message || "Unable to reach local service");
  elements.connectionTitle.textContent = healthy ? "API connected" : "API unavailable";
  elements.connectionSubtitle.textContent = healthy ? "Local service is online" : "Check backend connection";
  elements.connectionDot.className = `connection-dot ${healthy ? "is-online" : "is-offline"}`;
}

async function loadDashboard({ quiet = false } = {}) {
  if (!quiet) {
    elements.pageError.hidden = true;
    elements.studentRows.innerHTML = '<tr><td colspan="5"><div class="loading-state"><span class="spinner"></span>Loading student profiles…</div></td></tr>';
    elements.resultCount.textContent = "Loading…";
  }

  const [healthResult, studentResult] = await Promise.allSettled([studentApi.health(), studentApi.list()]);
  const healthy = healthResult.status === "fulfilled" && String(healthResult.value?.status).toUpperCase() === "UP";
  setApiStatus(healthy, healthResult.status === "rejected" ? healthResult.reason.message : "");

  if (studentResult.status === "fulfilled" && Array.isArray(studentResult.value)) {
    students = studentResult.value;
    renderStats();
    renderStudents();
    populateTaskStudents();
    return true;
  }

  if (!quiet) {
    const message = studentResult.status === "rejected"
      ? studentResult.reason.message
      : "The API returned an unexpected student list.";
    elements.pageError.textContent = message;
    elements.pageError.hidden = false;
    elements.studentRows.innerHTML = `<tr><td colspan="5"><div class="empty-state error-state"><div class="empty-icon">!</div><strong>Student data could not be loaded</strong><span>${escapeHtml(message)}</span><button class="button button-outline retry-button" type="button" data-action="refresh">Try again</button></div></td></tr>`;
    elements.resultCount.textContent = "Unavailable";
    elements.footerCount.textContent = "Student records could not be loaded";
    elements.totalStudents.textContent = "—";
    elements.branchCount.textContent = "—";
    elements.yearCount.textContent = "—";
    elements.navStudentCount.textContent = "—";
    students = [];
    selectedTaskStudentId = "";
    populateTaskStudents();
    elements.taskRows.innerHTML = '<div class="task-empty task-error"><strong>Student list unavailable</strong><span>Load students before choosing a task owner.</span></div>';
    elements.taskResultCount.textContent = "Unavailable";
    elements.taskFooter.textContent = "Student data is required before tasks can be loaded.";
  }
  return false;
}

function showDialog(mode, profile = null) {
  dialogMode = mode;
  currentProfile = profile;
  elements.formError.hidden = true;
  elements.profileActions.hidden = true;
  elements.dialogLoading.hidden = true;
  elements.profileView.hidden = true;
  elements.studentForm.hidden = true;
  elements.dialogTitle.textContent = mode === "create" ? "Add student" : mode === "edit" ? "Edit student" : "Student profile";
  elements.dialogEyebrow.textContent = mode === "create" ? "NEW PROFILE" : mode === "edit" ? "UPDATE DETAILS" : "STUDENT PROFILE";

  if (mode === "create" || mode === "edit") {
    const form = elements.studentForm;
    form.reset();
    elements.emailHint.textContent = mode === "edit" && !profile?.email
      ? "Email is not included in the profile API response. Re-enter the current email to keep it unchanged."
      : "Used for student contact and duplicate checking.";
    if (profile) {
      form.elements.name.value = profile.name ?? "";
      form.elements.email.value = profile.email ?? "";
      form.elements.branch.value = profile.branch ?? "";
      form.elements.academicYear.value = profile.academicYear == null ? "" : String(profile.academicYear);
    }
    elements.saveStudentButton.textContent = mode === "create" ? "Add student" : "Save changes";
    elements.studentForm.hidden = false;
    elements.studentDialog.showModal();
    return;
  }

  elements.dialogLoading.hidden = false;
  elements.studentDialog.showModal();
  studentApi.get(profile.studentId).then((result) => {
    currentProfile = result;
    elements.dialogLoading.hidden = true;
    elements.profileView.innerHTML = `
      <div class="profile-hero"><span class="avatar avatar-${colorFor(result.name)} avatar-large">${escapeHtml(initials(result.name))}</span><div><h3>${escapeHtml(result.name)}</h3><p>Student ID #${escapeHtml(result.studentId)}</p></div></div>
      <div class="profile-details"><div><span>Branch</span><strong>${escapeHtml(result.branch ?? "—")}</strong></div><div><span>Academic year</span><strong>Year ${escapeHtml(result.academicYear ?? "—")}</strong></div><div><span>Student ID</span><strong>#${escapeHtml(result.studentId)}</strong></div></div>`;
    elements.profileView.hidden = false;
    elements.profileActions.hidden = false;
  }).catch((error) => {
    elements.dialogLoading.hidden = true;
    elements.profileView.innerHTML = `<div class="dialog-error"><strong>Could not load this profile</strong><span>${escapeHtml(error.message)}</span></div>`;
    elements.profileView.hidden = false;
  });
}

function closeDialog() {
  elements.studentDialog.close();
}

elements.addStudentButton.addEventListener("click", () => showDialog("create"));
elements.refreshButton.addEventListener("click", () => loadDashboard());
elements.studentSearch.addEventListener("input", renderStudents);
elements.closeDialogButton.addEventListener("click", closeDialog);
elements.cancelFormButton.addEventListener("click", closeDialog);
elements.editFromProfileButton.addEventListener("click", () => showDialog("edit", currentProfile));
elements.menuButton.addEventListener("click", () => {
  elements.sidebar.classList.add("sidebar-open");
  elements.sidebarScrim.classList.add("scrim-visible");
});
elements.sidebarScrim.addEventListener("click", () => {
  elements.sidebar.classList.remove("sidebar-open");
  elements.sidebarScrim.classList.remove("scrim-visible");
});

document.querySelectorAll(".nav-link").forEach((link) => link.addEventListener("click", () => {
  document.querySelectorAll(".nav-link").forEach((item) => item.classList.remove("active"));
  link.classList.add("active");
  elements.breadcrumbCurrent.textContent = link.dataset.section === "students" ? "Students"
    : link.dataset.section === "tasks" ? "Tasks" : link.dataset.section === "analytics" ? "Analytics" : "Overview";
  if (link.dataset.section === "analytics") loadAnalytics();
  elements.sidebar.classList.remove("sidebar-open");
  elements.sidebarScrim.classList.remove("scrim-visible");
}));

elements.studentRows.addEventListener("click", (event) => {
  const button = event.target.closest("[data-action]");
  if (!button) return;
  if (button.dataset.action === "add") showDialog("create");
  if (button.dataset.action === "refresh") loadDashboard();
  const profile = students.find((student) => String(student.studentId) === button.dataset.id);
  if (button.dataset.action === "view" && profile) showDialog("view", profile);
  if (button.dataset.action === "edit" && profile) showDialog("edit", profile);
});

elements.studentForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  elements.formError.hidden = true;
  const formData = new FormData(elements.studentForm);
  const student = {
    name: String(formData.get("name") ?? "").trim(),
    email: String(formData.get("email") ?? "").trim(),
    branch: String(formData.get("branch") ?? ""),
    academicYear: Number(formData.get("academicYear")),
  };
  elements.saveStudentButton.disabled = true;
  elements.saveStudentButton.textContent = dialogMode === "create" ? "Adding…" : "Saving…";
  try {
    if (dialogMode === "create") await studentApi.create(student);
    else await studentApi.update(currentProfile.studentId, student);
    closeDialog();
    await loadDashboard({ quiet: true });
    showNotice(dialogMode === "create" ? "Student added successfully." : "Student profile updated successfully.");
  } catch (error) {
    elements.formError.textContent = error.message;
    elements.formError.hidden = false;
  } finally {
    elements.saveStudentButton.disabled = false;
    elements.saveStudentButton.textContent = dialogMode === "create" ? "Add student" : "Save changes";
  }
});

elements.taskStudentSelect.addEventListener("change", () => {
  selectedTaskStudentId = elements.taskStudentSelect.value;
  tasks = [];
  loadTasks();
});
elements.refreshAnalyticsButton.addEventListener("click", loadAnalytics);
elements.addTaskButton.addEventListener("click", () => showTaskDialog("create"));
elements.refreshTasksButton.addEventListener("click", () => loadTasks());
elements.closeTaskDialogButton.addEventListener("click", closeTaskDialog);
elements.cancelTaskButton.addEventListener("click", closeTaskDialog);

elements.taskRows.addEventListener("click", async (event) => {
  const button = event.target.closest("[data-task-action]");
  if (!button) return;
  const action = button.dataset.taskAction;
  if (action === "add") {
    showTaskDialog("create");
    return;
  }
  if (action === "refresh") {
    loadTasks();
    return;
  }
  const task = tasks.find((item) => String(item.taskId) === button.dataset.taskId);
  if (!task) return;
  if (action === "edit") {
    showTaskDialog("edit", task);
    return;
  }
  if (action === "delete" && !window.confirm(`Delete task “${task.title}”?`)) return;

  button.disabled = true;
  try {
    if (action === "complete") await taskApi.complete(selectedTaskStudentId, task.taskId);
    if (action === "delete") await taskApi.delete(selectedTaskStudentId, task.taskId);
    await loadTasks();
    await loadAnalytics();
    showNotice(action === "complete" ? "Task marked complete." : "Task deleted.");
  } catch (error) {
    button.disabled = false;
    showNotice(error.message, "error");
  }
});

elements.taskForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  elements.taskFormError.hidden = true;
  const title = String(new FormData(elements.taskForm).get("title") ?? "").trim();
  if (!title) {
    elements.taskFormError.textContent = "Enter a task title.";
    elements.taskFormError.hidden = false;
    return;
  }

  elements.saveTaskButton.disabled = true;
  elements.saveTaskButton.textContent = editingTaskId === null ? "Adding…" : "Saving…";
  try {
    if (editingTaskId === null) {
      await taskApi.create(selectedTaskStudentId, { title });
    } else {
      await taskApi.update(selectedTaskStudentId, editingTaskId, {
        title,
        completed: elements.taskForm.elements.completed.checked,
      });
    }
    const wasCreate = editingTaskId === null;
    closeTaskDialog();
    await loadTasks();
    await loadAnalytics();
    showNotice(wasCreate ? "Task added successfully." : "Task updated successfully.");
  } catch (error) {
    elements.taskFormError.textContent = error.message;
    elements.taskFormError.hidden = false;
  } finally {
    elements.saveTaskButton.disabled = false;
    elements.saveTaskButton.textContent = editingTaskId === null ? "Add task" : "Save changes";
  }
});

document.addEventListener("keydown", (event) => {
  if ((event.metaKey || event.ctrlKey) && event.key.toLowerCase() === "k") {
    event.preventDefault();
    elements.studentSearch.focus();
  }
});

loadDashboard();
