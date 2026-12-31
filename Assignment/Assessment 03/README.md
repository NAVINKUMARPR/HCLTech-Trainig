# Assessment 3: Git Fundamentals and Collaboration

## Requirements Covered
1. **Git Repository & README**: Initialized a standalone Java/Maven Git repository (`student-record-app`) on branch `main` with `README.md` (`fc60744`) and base student record classes (`5f793e8`).
2. **Feature Branch Workflow**: Created `feature/department-analytics`, implemented `findByDepartment` and `calculateAverageGpa` in `StudentRecordManager.java` plus console output in `StudentRecordApp.java`, committed (`6628d9e`), and merged into `main` with `--no-ff` (`7a5187a`).
3. **Deliberate Merge Conflict & Resolution**: Created two diverging branches from `main` (`feature/honors-threshold` and `feature/grading-labels`) modifying `Student.academicStanding()`. Merged `feature/honors-threshold` (`43ada2c`), triggered the merge conflict when merging `feature/grading-labels`, resolved it by combining the 4-tier GPA thresholds with descriptive labels (`1a7cbbe`), and verified compilation via Maven. See [MERGE_CONFLICT_RESOLUTION.md](MERGE_CONFLICT_RESOLUTION.md).
4. **Java/Maven `.gitignore`**: Configured `student-record-app/.gitignore` to ignore `target/`, `*.class`, `*.jar`/`*.war`/`*.zip`, Maven release/wrapper artifacts, IDE files (`.idea/`, `*.iml`, `.vscode/`, `.settings/`), logs, and OS metadata. Verified with `git status --ignored -s` (`!! target/`).
5. **Remote Repository Push & Pull**: Created a bare remote repository (`remote-repo.git`), connected it as `origin`, pushed `main` and all feature branches (`git push -u origin main`, `git push origin --all`), pushed a collaborator commit (`4cc2cb2`) to the remote, and ran `git pull origin main` in the primary repository to fast-forward `1a7cbbe..4cc2cb2`.

---

## Submission Deliverables

```text
Assignment/Assessment 03/
├── README.md                       # Assessment 3 overview and verification guide
├── MERGE_CONFLICT_RESOLUTION.md    # Step-by-step conflict trigger & resolution log
├── TERMINAL_OUTPUT.txt             # Captured Git and Maven CLI output
├── student-record-app.zip          # Local Git repository archive (includes .git/)
├── remote-repo.git/                # Local bare remote repository (origin)
└── student-record-app/             # Standalone Java/Maven Git repository
    ├── .gitignore
    ├── pom.xml
    ├── README.md
    └── src/main/java/com/hcl/studentrecord/
        ├── Student.java
        ├── StudentRecordManager.java
        └── StudentRecordApp.java
```

---

## Commit History (`git log --oneline --graph --decorate --all`)

```text
* 4cc2cb2 (HEAD -> main, origin/main) Add student S105 (Kavya Menon) from remote collaborator
*   1a7cbbe Resolve merge conflict between honors-threshold and grading-labels in Student.java
|\  
| * aa73aaf (origin/feature/grading-labels, feature/grading-labels) Update academic standing labels to descriptive tiers
* |   43ada2c Merge branch 'feature/honors-threshold' into main
|\ \  
| |/  
|/|   
| * 6ba66b3 (origin/feature/honors-threshold, feature/honors-threshold) Refine GPA thresholds with Merit tier in academicStanding
|/  
*   7a5187a Merge branch 'feature/department-analytics' into main
|\  
| * 6628d9e (origin/feature/department-analytics, feature/department-analytics) Add department filter and average GPA analytics feature
|/  
* 5f793e8 Add base Java/Maven Student Record application
* fc60744 Initialize repository with README.md and Java/Maven .gitignore
```

---

## Build, Run & Optional GitHub Remote Push

Run the application from `Assignment/Assessment 03/student-record-app`:
```powershell
mvn clean compile exec:java -q
```

To also push this standalone repository to a GitHub repository URL:
```powershell
git remote set-url origin https://github.com/<your-username>/<your-repo>.git
git push -u origin --all
```
