from collections import defaultdict


import matplotlib
matplotlib.use('TkAgg')
import matplotlib.pyplot as plt
import requests



# GitLab instance URL
GITLAB_URL = "https://git.cs.dal.ca/api/v4"

# Personal Access Token (store securely!)
# ACCESS_TOKEN = "ACCESS_TOKEN"

ISSUE_LABELS = "CI/CD,Deployment,CodeReport,Sprint 4"

# Project details
PROJECT_ID = "120159"

headers = {"Private-Token": ACCESS_TOKEN, "Content-Type": "application/json"}

url = f"{GITLAB_URL}/projects/{PROJECT_ID}/issues?scope=all&per_page=50"


if __name__ == "__main__":
    response = requests.get(url, headers=headers)
    issues = response.json() if response.status_code == 200 else []

    # Categorizing tasks
    milestone_issues = {"milestone 1": 0, "milestone 2": 0,"un": 0}
    milestone_weights = {"milestone 1": 0, "milestone 2": 0,"un": 0}
    task_labels = defaultdict(int)
    completed_issues = 0
    pending_issues = 0
    category_count = {"Flutter": 0, "Frontend": 0, "Backend": 0, "Spring boot": 0}

    assignee_tasks = defaultdict(int)
    assignee_weights = defaultdict(int)
    assignee_issues = defaultdict(int)

    for issue in issues:
        if issue.get("state") == "closed":
            completed_issues += 1
        else:
            pending_issues += 1


        milestone = issue.get("milestone",{"title":"un"})
        milestone = milestone.get("title").lower() if milestone is not None else "un"
        weight = issue.get("weight", 0)
        weight = weight if weight is not None else 0
        assignees = issue.get("assignees", [])

        if milestone in milestone_issues.keys():
            milestone_issues[milestone] += 1
            milestone_weights[milestone] += weight

        for label in issue.get("labels", []):
            task_labels[label] += 1
            if label in category_count:
                category_count[label] += 1

        assignees = issue.get("assignees", [])
        for assignee in assignees:
            assignee_name = assignee.get("name", "Unassigned")
            assignee_tasks[assignee_name] += 1
            assignee_weights[assignee_name] += weight
            assignee_issues[assignee_name] += 1

    # Generate Report
    report = "Task Report:\n\n"
    report += "Tasks by Labels:\n"
    for label, count in task_labels.items():
        report += f"- {label}: {count} tasks\n"

    report += "\nMilestone Issues:\n"
    for milestone, count in milestone_issues.items():
        report += f"- {milestone}: {count} tasks\n"

    report += f"\nCompleted Issues: {completed_issues}\n"
    report += f"Pending Issues: {pending_issues}\n"

    print(report)
    # Pie Chart for Task Labels
    plt.figure(figsize=(6, 6))
    plt.pie(task_labels.values(), labels=task_labels.keys(), autopct="%1.1f%%", startangle=140)
    plt.title("Task Distribution by Labels")
    plt.show()

    # Bar Chart for Milestones
    plt.figure(figsize=(6, 4))
    plt.bar(milestone_issues.keys(), milestone_issues.values(), color=['blue', 'green'])
    plt.xlabel("Milestones")
    plt.ylabel("Number of Issues")
    plt.title("Issues per Milestone")
    plt.show()

    # Circular Chart for Completed vs Pending Issues
    labels = ["Completed", "Pending"]
    data = [completed_issues, pending_issues]
    plt.figure(figsize=(6, 6))
    plt.pie(data, labels=labels, autopct="%1.1f%%", startangle=90, colors=["green", "red"])
    plt.title("Completed vs Pending Issues")
    plt.show()

    # Pie Chart for Task Distribution by Category
    plt.figure(figsize=(6, 6))
    plt.pie(category_count.values(), labels=category_count.keys(), autopct="%1.1f%%", startangle=140)
    plt.title("Task Distribution by Category")
    plt.show()

    # Bar Chart for Milestone Weights
    plt.figure(figsize=(6, 4))
    plt.bar(milestone_weights.keys(), milestone_weights.values(), color=['purple', 'orange'])
    plt.xlabel("Milestones")
    plt.ylabel("Total Weight")
    plt.title("Weights per Milestone")
    plt.show()

    # Bar Chart for Tasks Completed by Assignee & Equivalent Weights
    assignees = list(assignee_tasks.keys())
    tasks_completed = list(assignee_tasks.values())
    weights = list(assignee_weights.values())

    fig, ax1 = plt.subplots(figsize=(8, 5))
    ax2 = ax1.twinx()
    ax1.bar(assignees, tasks_completed, color='blue', label='Tasks Completed')
    ax2.plot(assignees, weights, color='red', marker='o', label='Equivalent Weights')

    ax1.set_xlabel("Assignees")
    ax1.set_ylabel("Number of Tasks", color='blue')
    ax2.set_ylabel("Total Weight", color='red')
    plt.title("Tasks Completed by Assignee & Equivalent Weights")
    fig.autofmt_xdate(rotation=45)
    plt.show()
