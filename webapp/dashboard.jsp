<%@ page session="true" import="model.LostReport,java.util.List" %>
<%! private String escapeHtml(String value) { if (value == null) return ""; return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace(String.valueOf((char) 34), "&quot;").replace(String.valueOf((char) 39), "&#x27;"); } %>
<%
    if (session.getAttribute("username") == null) {
        response.sendRedirect(request.getContextPath() + "/account.html");
        return;
    }
    String displayName = escapeHtml((String) session.getAttribute("username"));
    List<LostReport> lostReports = (List<LostReport>) request.getAttribute("lostReports");
    if (lostReports == null) lostReports = java.util.Collections.emptyList();
%><!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Campus Lost & Found</title>

    <!-- Icon library -->
    <link href="https://cdn.lineicons.com/5.1/line/lineicons.css" rel="stylesheet">

    <!-- Tailwind CSS -->
    <script src="https://cdn.tailwindcss.com"></script>

    <!-- Fonts -->
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap"
        rel="stylesheet">

    <style>
        html { scroll-behavior: smooth; }
        body { min-height: 100vh; }
        .dashboard-card { box-shadow: 0 3px 10px rgba(23, 36, 58, 0.08); }
        .soft-input::placeholder { color: #98A2B3; }

        /* Elements animate only after they enter the visible part of the page. */
        .js .scroll-reveal, .js .dashboard-card {
            opacity: 0;
            transform: translateY(20px);
        }

        .js .scroll-reveal.is-visible, .js .dashboard-card.is-visible {
            opacity: 1;
            transform: translateY(0);
            transition: opacity 550ms ease-out, transform 550ms ease-out;
            transition-delay: var(--delay, 0ms);
        }

        .dashboard-card { transition: transform 180ms ease, box-shadow 180ms ease; }
        .dashboard-card:hover { transform: translateY(-3px); box-shadow: 0 12px 24px rgba(23, 36, 58, 0.10); }

        /* Small hover and press feedback for the buttons already in the page. */
        button {
            transition: transform 180ms ease, box-shadow 180ms ease, background-color 180ms ease, border-color 180ms ease, color 180ms ease;
        }
        button:hover:not(:disabled) { transform: translateY(-2px); }
        button:active:not(:disabled) { transform: translateY(1px) scale(0.98); }
        button i { transition: transform 180ms ease; }
        button:hover i { transform: translateX(2px); }

        /* A lightweight underline makes navigation feel responsive without adding new markup. */
        nav a { position: relative; }
        nav a::after {
            content: "";
            position: absolute;
            left: 0;
            right: 0;
            bottom: -8px;
            height: 2px;
            background: #4F46E5;
            transform: scaleX(0);
            transform-origin: left;
            transition: transform 180ms ease;
        }
        nav a:hover::after { transform: scaleX(1); }

        input { transition: border-color 180ms ease, box-shadow 180ms ease; }
        input:focus { box-shadow: 0 0 0 4px rgba(79, 70, 229, 0.12); }

        @media (prefers-reduced-motion: reduce) {
            .js .scroll-reveal, .js .dashboard-card {
                opacity: 1;
                transform: none;
                transition: none;
            }

            button, button i, nav a::after, input { transition: none; }
        }
    </style>
</head>
<body class="bg-[#F5F8FC] text-[#26344A] font-['Inter']">

    <!-- ================= NAVBAR ================= -->
    <header class="sticky top-0 z-50 bg-white border-b border-[#E2E8F0]">
        <div class="max-w-[1440px] mx-auto h-[78px] px-6 lg:px-8 flex items-center">
            <div class="flex items-center gap-3 shrink-0">
                <div class="w-10 h-10 rounded-xl bg-[#4F46E5] text-white flex items-center justify-center shadow-sm das">
                    <i class="lni lni-search-1 text-xl"></i>
                </div>
                <div>
                    <h1 class="font-semibold text-[20px] leading-none text-[#26344A]">UniFind</h1>
                    <p class="text-xs text-[#687A98] mt-1">University lost & found</p>
                </div>
            </div>

            <nav class="hidden md:flex items-center left-4  gap-8 mx-auto">
                <a href="#" class="text-[#4F46E5] font-semibold text-sm">Directory</a>
                <a href="report-lost.html" class="text-[#687A98] hover:text-[#4F46E5] text-sm font-medium transition">Report lost</a>
                <a href="report-found.html" class="text-[#687A98] hover:text-[#4F46E5] text-sm font-medium transition">Report found</a>
            </nav>

            

                <button class="w-10 h-10 -translate-x-2 rounded-xl border border-[#E1E8F0] bg-white flex items-center justify-center text-[#26344A] hover:border-[#4F46E5] transition">
                    <i class="lni lni-alarm-1 text-lg"></i>
                </button>

                <button id="accountButton" aria-expanded="false" aria-controls="accountPanel" class="flex items-center gap-2">
                    <span class="w-10 h-10 rounded-full overflow-hidden bg-[#DDE5F0] flex items-center justify-center text-[#4F46E5] font-semibold text-sm"><%= displayName.substring(0, 1).toUpperCase() %></span>
                </button>

                <div id="accountPanel" aria-hidden="true"
                    class="hidden absolute right-6 top-[70px] w-[360px] bg-white text-[#26344A] rounded-2xl border border-[#E1E8F0] shadow-xl overflow-hidden">
                    <div class="px-6 pt-6 pb-5 border-b border-[#E8EDF3]">
                        <p class="text-xs uppercase tracking-[0.12em] text-[#4F46E5] font-semibold">Account</p>
                        <h2 class="mt-2 text-2xl font-semibold">Welcome back</h2>
                        <p class="mt-1 text-sm text-[#687A98]">Sign in to manage your lost & found reports.</p>
                    </div>
                    <div class="p-6">
<p class="text-sm">Signed in as <strong><%= displayName %></strong></p>
<% if ("ADMIN".equals(session.getAttribute("role"))) { %><a href="<%= request.getContextPath() %>/admin/reports" class="mt-4 block text-sm font-semibold text-[#4F46E5]">Review submitted reports</a><% } %>
<form action="logout" method="post"><button type="submit" class="w-full h-10 mt-4 rounded-xl border border-[#D4DDE9] text-sm font-semibold">Sign out</button></form>
</div>
                </div>
            </div>
        </div>
    </header>

    <main class="max-w-[1440px] mx-auto px-6 lg:px-8 py-7">

        <!-- ================= HERO ================= -->
        <section class="scroll-reveal bg-[#4F46E5] rounded-2xl px-7 lg:px-8 py-7 text-white shadow-[0_4px_8px_rgba(79,70,229,0.18)]">
            <div class="flex flex-col lg:flex-row lg:items-center lg:justify-between gap-7">
                <div>
                    <p class="text-sm font-semibold tracking-wide text-white/95">Campus-wide recovery network</p>
                    <h2 class="mt-2 text-[34px] lg:text-[38px] leading-tight font-semibold tracking-[-0.025em]">Find what matters, faster.</h2>
                    <p class="mt-2 text-sm lg:text-base text-white/90">Search active reports across campus or start a calm, guided report in under three minutes.</p>
                </div>
                <div class="flex flex-wrap gap-3 shrink-0">
                    <button  class="h-12 px-5 rounded-xl bg-white text-[#26344A] font-semibold text-sm flex items-center gap-2 hover:bg-[#F8FAFC] transition">
                       <a href="report-lost.html"> <i class="lni lni-search-1 text-base"></i> I lost something</a>
                    </button>
                    <button  class="h-12 px-5 rounded-xl border border-white/70 text-white font-semibold text-sm flex items-center gap-2 hover:bg-white/10 transition">
                       <a href="report-found.html"><i class="lni lni-plus text-base"></i> I found something</a>
                    </button>
                </div>
            </div>
        </section>

        <!-- DASHBOARD CONTENT -->
        <section class="mt-6">
            <% if (Boolean.TRUE.equals(request.getAttribute("reportSubmitted"))) { %>
            <div role="status" class="mb-5 rounded-xl border border-emerald-200 bg-emerald-50 px-5 py-4 text-sm text-emerald-800">Your lost item report was submitted and saved.</div>
            <% } %>
            <% if (Boolean.TRUE.equals(request.getAttribute("reportRetrieved"))) { %>
            <div role="status" class="mb-5 rounded-xl border border-emerald-200 bg-emerald-50 px-5 py-4 text-sm text-emerald-800">The report is marked as retrieved. The admin can see this update.</div>
            <% } %>
            <% if (lostReports.isEmpty()) { %>
            <div class="bg-white border border-[#DDE5EF] rounded-xl dashboard-card p-8 lg:p-12 text-center">
                <div class="mx-auto w-14 h-14 rounded-2xl bg-[#EEF2FF] flex items-center justify-center text-[#4F46E5]">
                    <i class="lni lni-inbox text-2xl"></i>
                </div>
                <h2 class="mt-5 text-xl font-semibold">No items have been added yet</h2>
                <p class="mt-2 max-w-lg mx-auto text-sm leading-6 text-[#687A98]">This space is ready for your lost and found items.</p>
                <div class="mt-6 flex flex-wrap justify-center gap-3">
                    <a href="report-lost.html" class="h-11 px-5 rounded-xl bg-[#4F46E5] text-white font-semibold text-sm inline-flex items-center">Report a lost item</a>
                    <a href="report-found.html" class="h-11 px-5 rounded-xl border border-[#DDE5EF] text-[#26344A] font-semibold text-sm inline-flex items-center">Report a found item</a>
                </div>
            </div>
            <% } else { %>
            <h2 class="mb-4 text-xl font-semibold">Your lost item reports</h2>
            <div class="grid grid-cols-1 lg:grid-cols-2 gap-4">
                <% for (LostReport report : lostReports) { %>
                <article class="bg-white border border-[#DDE5EF] rounded-xl dashboard-card p-5">
                    <div class="flex items-center justify-between gap-3">
                        <span class="inline-flex rounded-full bg-[#EEF2FF] px-3 py-1 text-xs font-semibold text-[#4F46E5]">Lost</span>
                        <span class="rounded-full bg-slate-100 px-3 py-1 text-xs font-semibold"><%= escapeHtml(report.getStatus()) %></span>
                    </div>
                    <h3 class="mt-3 text-lg font-semibold"><%= escapeHtml(report.getItemName()) %></h3>
                    <p class="mt-2 text-sm text-[#687A98]"><%= escapeHtml(report.getItemType()) %> · <%= escapeHtml(report.getLocation()) %></p>
                    <p class="mt-2 text-sm text-[#687A98]">Lost on <%= escapeHtml(report.getDate()) %><% if (report.getTime() != null && !report.getTime().isEmpty()) { %> at <%= escapeHtml(report.getTime()) %><% } %></p>
                    <% if (report.getDescription() != null && !report.getDescription().isEmpty()) { %>
                    <p class="mt-3 text-sm leading-6"><%= escapeHtml(report.getDescription()) %></p>
                    <% } %>
                    <% if (!"Retrieved".equals(report.getStatus())) { %>
                    <form class="mt-4" action="<%= request.getContextPath() %>/my-reports/retrieved" method="post" onsubmit="return confirm('Mark this item as retrieved?');">
                        <input type="hidden" name="reportId" value="<%= report.getId() %>">
                        <button type="submit" class="rounded-lg border border-[#DDE5EF] px-4 py-2 text-sm font-semibold hover:border-[#4F46E5]">I got this item back</button>
                    </form>
                    <% } %>
                </article>
                <% } %>
            </div>
            <% } %>
        </section>
    </main>

    <!-- ================= FOOTER ================= -->
    <footer class="scroll-reveal border-t border-[#DDE5EF] bg-white">
        <div class="max-w-[1440px] mx-auto px-6 lg:px-8 py-6 text-sm text-[#687A98]">
            UniFind · Lost &amp; Found
        </div>
    </footer>
    <!-- ================= ACCOUNT AND ANIMATION JS ================= -->
    <script>
        // This class ensures that content is hidden for animation only when JavaScript is available.
        document.documentElement.classList.add("js");
          const cards = document.querySelectorAll(".dashboard-card");

    cards.forEach((card, index) => {
        card.style.setProperty("--delay", (index * 50) + "ms");
    });
        // Show each section once when it enters the screen while the user scrolls.
        const scrollItems = document.querySelectorAll(".scroll-reveal, .dashboard-card");

        if ("IntersectionObserver" in window) {
            const scrollObserver = new IntersectionObserver(function (entries) {
                entries.forEach(function (entry) {
                    if (entry.isIntersecting) {
                        entry.target.classList.add("is-visible");
                        scrollObserver.unobserve(entry.target);
                    }
                });
            }, { threshold: 0.15 });

            scrollItems.forEach(function (item) {
                scrollObserver.observe(item);
            });
        } else {
            // Older browsers show all content without scroll animation.
            scrollItems.forEach(function (item) {
                item.classList.add("is-visible");
            });
        }

            const accountButton = document.getElementById("accountButton");
        const accountPanel = document.getElementById("accountPanel");
        accountButton.addEventListener("click", function () {
            const isOpen = !accountPanel.classList.contains("hidden");
            accountPanel.classList.toggle("hidden");
            accountButton.setAttribute("aria-expanded", String(!isOpen));
        });
    </script>


</body>
</html>


