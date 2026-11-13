# Group39 — SDAMS NetBeans project

This is a NetBeans Java with Ant project skeleton aligned to the SDAMS team agreement v1.2.

## Open in NetBeans
1. Extract the ZIP completely.
2. Open NetBeans.
3. Select **File → Open Project**.
4. Browse to the extracted `Group39` folder (the folder containing `build.xml` and `nbproject`).
5. Select `Group39` and click **Open Project**.

If NetBeans asks for a Java platform, select or configure **JDK 17**.

## Included
- NetBeans Ant project metadata: `build.xml`, `nbproject/project.xml`, and `nbproject/project.properties`
- `src/group39/` package skeleton and Person D placeholder classes
- `data/users.txt` with the agreed header
- README and ownership notes

## Person D ownership
- `group39.model`: `BaseRecord`, `User`, `Staff`, user subclasses, `Role`, `AccountStatus`, `Discipline`
- `group39.util`: `FileHandler`, `IdGenerator`, `DateUtil`, `FormatUtil`, `Validator`
- `group39.service.UserService`
- `group39.gui.admin.AdministratorDashboard`
- `group39.gui.manager`: `ManagerDashboard`, `ManageAdministratorsPanel`, `StaffReportPanel`
- `data/users.txt`

## Important
The Java files are placeholders, not completed implementations. Other members' packages are included only as folders and ownership notes. Follow the exact method signatures and file formats in the team's v1.2 agreement.

The project is a compilable project skeleton only after the required Java classes are implemented; no application `Main` class is included because that belongs to Person C.
