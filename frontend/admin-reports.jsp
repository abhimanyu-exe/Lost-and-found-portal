<%@ page session="true" import="model.AdminReport,java.util.List" %>
<%! private String escapeHtml(String value) {
    if (value == null) return "";
    return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            .replace(String.valueOf((char) 34), "&quot;")
            .replace(String.valueOf((char) 39), "&#x27;");
} %>
<%
    if (session.getAttribute("role") == null || !"ADMIN".equals(session.getAttribute("role"))) {
        response.sendError(403, "Admin access required");
        return;
    }
    List<AdminReport> reports = (List<AdminReport>) request.getAttribute("reports");
    if (reports == null) reports = java.util.Collections.emptyList();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Review reports | UniFind</title>
    <script src="https://cdn.tailwindcss.com"></script>
</head>
<body class="min-h-screen bg-slate-50 text-slate-800">
    <main class="mx-auto max-w-5xl px-5 py-10">
        <div class="flex flex-wrap items-center justify-between gap-4">
            <div>
                <p class="text-sm font-semibold text-indigo-600">UniFind administration</p>
                <h1 class="mt-1 text-3xl font-bold">Lost reports to review</h1>
            </div>
            <a href="<%= request.getContextPath() %>/dashboard.html" class="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-semibold">Back to dashboard</a>
        </div>

        <% if ("true".equals(request.getParameter("updated"))) { %>
        <p role="status" class="mt-6 rounded-lg border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-800">Report marked as reviewed.</p>
        <% } %>

        <% if (reports.isEmpty()) { %>
        <section class="mt-8 rounded-xl border border-slate-200 bg-white p-8 text-center">
            <h2 class="text-lg font-semibold">No reports have been submitted yet</h2>
            <p class="mt-2 text-sm text-slate-500">New lost reports will appear here for review.</p>
        </section>
        <% } else { %>
        <section class="mt-8 space-y-4">
            <% for (AdminReport report : reports) { %>
            <article class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
                <div class="flex flex-wrap items-start justify-between gap-3">
                    <div>
                        <p class="text-xs font-semibold uppercase tracking-wide text-indigo-600"><%= escapeHtml(report.getItemType()) %> · Lost</p>
                        <h2 class="mt-1 text-xl font-semibold"><%= escapeHtml(report.getItemName()) %></h2>
                    </div>
                    <span class="rounded-full bg-slate-100 px-3 py-1 text-xs font-semibold"><%= escapeHtml(report.getStatus()) %></span>
                </div>
                <dl class="mt-4 grid gap-3 text-sm sm:grid-cols-2">
                    <div><dt class="text-slate-500">Reported by</dt><dd class="font-medium"><%= escapeHtml(report.getOwnerEmail()) %></dd></div>
                    <div><dt class="text-slate-500">Location</dt><dd class="font-medium"><%= escapeHtml(report.getLocation()) %></dd></div>
                    <div><dt class="text-slate-500">Lost on</dt><dd class="font-medium"><%= escapeHtml(report.getDate()) %></dd></div>
                    <% if (report.getDescription() != null && !report.getDescription().isEmpty()) { %>
                    <div class="sm:col-span-2"><dt class="text-slate-500">Details</dt><dd class="mt-1 whitespace-pre-wrap"><%= escapeHtml(report.getDescription()) %></dd></div>
                    <% } %>
                </dl>
                <% if (!"Reviewed".equals(report.getStatus())) { %>
                <form class="mt-5" action="<%= request.getContextPath() %>/admin/reports" method="post">
                    <input type="hidden" name="reportId" value="<%= report.getId() %>">
                    <button type="submit" class="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white hover:bg-indigo-700">Mark reviewed</button>
                </form>
                <% } %>
            </article>
            <% } %>
        </section>
        <% } %>
    </main>
</body>
</html>
