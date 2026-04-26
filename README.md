# Team 5 - Community Communication Broadcast System
### 👥 Team member
| Name | Tasks |
|------|------|
| **[Alex](https://git.cardiff.ac.uk/c21062959)**| [Organisation & Category Blocks (Main Street)](https://git.cardiff.ac.uk/c25090804/team-5-community-communication-broadcast-system/-/issues/9) |
| **[Hanseul](https://git.cardiff.ac.uk/c25020419)**| [Main Street Label Block](https://git.cardiff.ac.uk/c25090804/team-5-community-communication-broadcast-system/-/issues/3) |
| **[Kelly](https://git.cardiff.ac.uk/c25090804)**| [Category Block -> Secondary Street Navigation](https://git.cardiff.ac.uk/c25090804/team-5-community-communication-broadcast-system/-/issues/13) |
| **[Marina](https://git.cardiff.ac.uk/c25015946)**| [Non-Navigational Main Street Label](https://git.cardiff.ac.uk/c25090804/team-5-community-communication-broadcast-system/-/issues/4) |
| **[Abigail](https://git.cardiff.ac.uk/d21010909)**| [Organisation Block -> Info Panel (Main Street)](https://git.cardiff.ac.uk/c25090804/team-5-community-communication-broadcast-system/-/issues/5) |

### 📋 Proposal 
<details>
<summary>Before First Meeting - client's description</summary>
I propose a low cost and relatively simple, web based, broadcast system to enable organisers in a locality to broadcast to potential participants within their area. My preference would be to see the Free and Open Source community create, develop and support a package of software to enable groups of people in a defined local area to come together. 
 
A very basic computer server would provide a set of web pages for the local community. Local residents simply access this using a normal web browser. 
 
Local organisers would be allocated an access code and page by a local management group via suitable local outlets. These might be shops, cafes or other suitable venues according to availability in the area. The information placed by these organisers should be inherently public with minimal physical security implications. 
 
An organiser, be it individual or group, would be allocated a single web page allowing, possibly, simple graphics, some text and various linking information. Each page would be quite limited in scope. 
 
Pages would be presented to the end user within a logical map. That is, the map would NOT be organised geographically, but rather by logic. iThe user might see something like a street map, but each street would contain organisations of a single type with side streets for specialised subtypes.   
</details>

<details>
<summary>Summary</summary>
</details>

### [📄 Team Google Docs](https://docs.google.com/document/d/1TCQTJ9WdPIl_3yoZkP45uZT-DivfjgjuIRpB7j5X0mQ/edit?usp=sharing)

## 🛠️ Database Configuration (17.11.25)

The current **database is set up locally**, so after cloning the repository, please update the `spring.datasource.url`, `spring.datasource.username`, and `spring.datasource.password` values in `application.properties` to **match your personal setting**.

This section will be updated after our client meeting, depending on whether:
- a hosted server (with a dedicated URL) will be provided, or
- the system will continue to run on a local environment.

## 🧩 Branch Strategy
We follow a simplified Git branching model to keep our workflow clear and maintain high code quality.

- Main
    - The `main` branch is always stable, deployable, and production-ready.
    - All completed and reviewed work is merged into `main`.
- Develop
    - The `develop` branch is used for ongoing integration.
    - New features are merged here first, allowing the team to test changes together before they reach `main`.
- Feature
    - Each feature or issue should have its own branch.
    - Name format: `feature/<issue-number>-<short-description>`
        - Example: `feature/23-add-login-api`
    - Feature branches are always created from `develop` and merged back into `develop` via a merge request.

For more details, refer to the [Team Wiki: Code Quality & Git Workflow](https://git.cardiff.ac.uk/c25090804/team-5-community-communication-broadcast-system/-/wikis/Team/Code-Quality-and-Git-Workflow).

## 🧾 Commit Message Convention

All commits should follow this clear and consistent format:

| Type          | Description                                                          | Example                               |
| ------------- | -------------------------------------------------------------------- | ------------------------------------- |
| **feat:**     | Add a new feature                                                    | `feat: add menu detail page`          |
| **refactor:** | Refactor existing code without changing functionality                | `refactor: simplify controller logic` |
| **fix:**      | Fix a bug                                                            | `fix: correct form validation error`  |
| **chore:**    | Minor tasks, build or config changes, formatting, dependency updates | `chore: update gradle dependencies`   |

> Keep commit messages short but descriptive.
> Example good sequence:
>
> ```
> feat: add menuList page  
> fix: handle empty form input  
> refactor: clean up MenuService  
> chore: update README and project settings
> ```