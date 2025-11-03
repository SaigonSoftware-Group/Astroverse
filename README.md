# Capstone Project - **AstroVerse Website** - *Online Reading Novel Platform*

Instructor: **Truong Tuan Anh**

Students:
- [**Nguyen Duy**](https://github.com/duynguyen382) - 2012822
- [**Le Nguyen Phuoc Loc**](https://github.com/i-am-page) - 2153544
- [**Nguyen Le Thanh Dat**](https://github.com/thanhdat2605) - 2153276

---

## Table of Contents

- [Capstone Project - **AstroVerse Website** - *Online Reading Novel Platform*](#capstone-project---astroverse-website---online-reading-novel-platform)
  - [Table of Contents](#table-of-contents)
  - [General Info](#general-info)
  - [Application Description](#application-description)
  - [Orientation](#orientation)
  - [GitHub Workflow](#github-workflow)
    - [Main Branches](#main-branches)
      - [`develop` Branch](#develop-branch)
      - [`feat/<feature_position>/<feature_ticket>` Branch](#featfeature_positionfeature_ticket-branch)
      - [`release` Branch](#release-branch)
    - [Workflow Process](#workflow-process)
    - [Common Git Commands](#common-git-commands)
  - [How to Attach a Label When Creating a Pull Request (**in develop**)](#how-to-attach-a-label-when-creating-a-pull-request-in-develop)
  - [How to run project locally](#how-to-run-project-locally)
  - [Conclusion](#conclusion)

---

## General Info

**AstroVerse** is an online platform that distributes novels and comics, manages digital transactions, and provides social interaction services via the internet. It was developed by three team members: [**Nguyen Duy**](https://github.com/duynguyen382), [**Phuoc Loc**](https://github.com/i-am-page), and [**Thanh Dat**](https://github.com/thanhdat2605). The platform offers a seamless, personalized, and secure reading experience for users.

![AstroVerse Logo](https://via.placeholder.com/300.png)

---

## 🧩 Tech Stack

| Layer | Technology | Description |
| ------ | ----------- | ------------ |
| **Backend** | [Java Spring Boot](https://spring.io/projects/spring-boot) | RESTful API backend, handles business logic and data processing |
| **Frontend** | [Vue 3](https://vuejs.org/) | Reactive and component-based frontend framework for SPA |
| **Database** | [MongoDB](https://www.mongodb.com/) | NoSQL database for flexible document-based data storage |
| **Cloud Infrastructure** | [Amazon Web Services (AWS)](https://aws.amazon.com/) | Cloud platform used for deployment, hosting, and scaling |
| **Task Management** | [Notion](https://www.notion.so/) | Centralized platform for task tracking, documentation, and collaboration |
| **Development Process** | **Agile Scrum** | Iterative development with sprint planning, daily stand-ups, and retrospectives |

---

## Application Description

* **Goal**: To research and develop a website for reading novels using a **microservices architecture**, providing a smooth, personalized, and secure reading experience for users.
* **Key Features**:
    * **Automated Recommendations**: The system will suggest novels and comics based on user preferences and reading habits.
    * **Blockchain Integration**: Ensures secure transactions and digital content ownership using blockchain technology.
    * **Digital Marketplace**: Develops a marketplace for digital items such as digital content, NFTs, and other assets.
    * **Social Media Orientation**: Develops a social media platform for trading, sharing, and being yourself on the platform.

---

## Orientation

* Research and apply **microservices architecture**.
* Develop a feature for automatically recommending novels and comics based on user preferences.
* Integrate **blockchain technology** to secure digital transactions.
* Build a **digital marketplace** for items and NFTs.
* Develop and test features with **real data** to create a fully functional demo.

---

## GitHub Workflow

GitHub workflow is a method for managing source code and software development processes to ensure effective collaboration and minimize errors in software projects. This workflow helps manage new features, bug fixes, and releases clearly and organized.

### Main Branches

#### `develop` Branch
- **Description**: The main branch for feature development. All new changes, features, and improvements are done on the `develop` branch before being tested and released.
- **Process**:
  1. Clone this branch for development.

#### `feat/<feature_position>/<feature_ticket>` Branch
- **Description**: A branch dedicated to developing new features. Each feature is developed on a separate branch from `develop`.
- **Process**:
  1. Create a `feat/<feature_position>/<feature_ticket>` branch from `develop`. For example: `feat/be/VERSE-1`
  2. Develop the feature on this branch.
  3. When complete, push changes and create a pull request to merge into `develop`.

#### `release` Branch
- **Description**: The branch used to prepare for a release. Release branches are usually created from `develop` when a software version is ready to be released.
- **Process**:
  1. Create the `release/x.y.z` branch from `develop`, where `x.y.z` is the version number. You can refer to the version naming convention at [Semantic Versioning (SemVer)](https://semver.org) for guidance on how to name the version.
  2. Perform final bug fixes, update documentation, or make other last-minute changes.
  3. After testing and ready for release, merge into `main` and tag the release version.
  4. After release, merge the `release` branch back into `develop`.

### Workflow Process

1. **Initialize the Project**:
   - Clone the repository to your local machine:  
     ```bash
     git clone https://github.com/SaigonSoftware-01/DACN.git
     ```

2. **Develop New Feature**:
   - Create a `feat/<feature_position>/<feature_ticket>` branch from `develop`:  
     ```bash
     git checkout develop  
     git checkout -b feat/<feature_position>/<feature_ticket>
     ```
   - Develop and commit changes.
   - Push to GitHub:  
     ```bash
     git push origin feat/<feature_position>/<feature_ticket>
     ```
   - Create a pull request and attach a [label](#how-to-attach-a-label-when-creating-a-pull-request) to trigger the workflow for merging into `develop`.

3. **Prepare for Release**:
   - Create a `release/x.y.z` branch from `develop`:  
     ```bash
     git checkout develop  
     git checkout -b release/1.0.0
     ```
   - Make final changes, fixes, and updates.
   - Merge `release` into `main` after completion and tag the release:  
     ```bash
     git checkout main  
     git merge release/1.0.0  
     git tag -a v1.0.0 -m "Release version 1.0.0"
     ```
   - Merge `release` back into `develop` to ensure consistency.

4. **Release and Close Branches**:
   - Push `main` branch and tags to GitHub:  
     ```bash
     git push origin main --tags
     ```
   - Delete the `release` and `feat/...` branches after merging.

### Common Git Commands

- **Checkout Branch**:  
  `git checkout [branch-name]`

- **Create and Checkout New Branch**:  
  `git checkout -b [branch-name]`

- **Commit Changes**:  
  `git commit -m "Description of changes"`

- **Push Changes to GitHub**:  
  `git push origin [branch-name]`

- **Merge Branch**:  
  `git merge [branch-name]`

- **Create Tag**:  
  `git tag -a v1.0.0 -m "Release version 1.0.0"`

- **Delete Branch**:  
  `git branch -d [branch-name]`  
  `git push origin --delete [branch-name]`

- **Fetch Branch**:
  - `git fetch --all`: Fetch the latest version of all branches remotely.
  - `git fetch origin [branch-name]`: Fetch the latest version of the specific `[branch-name]` remotely.

- **Pull Branch**:
  - `git pull origin [branch-name]`

---

## How to Attach a Label When Creating a Pull Request (**in develop**)

To attach a label to a pull request in GitHub, follow these steps:

1. When you create a pull request, scroll down to the "Labels" section on the right-hand side.
2. Click the "Labels" drop-down menu.
3. Select the label(s) that correspond to the pull request.
4. The label will automatically be attached to the pull request, triggering the appropriate workflow.

You can create custom labels to suit different stages of the development process (e.g., `bug`, `feature`, `review`).

---

## How to run project locally

1. Setup environment for project
   `chmod +x env.sh
    source env.sh`

---

## Conclusion

**AstroVerse** is an innovative platform that aims to redefine the online reading experience by integrating modern technologies like **microservices** and **blockchain**. The development focuses on user-centric features such as **personalized recommendations**, **secure transactions**, and a **digital marketplace** for assets. With its robust architecture and engaging features, AstroVerse is positioned to provide a unique and interactive platform for readers and content creators.

---

*Project Links*:
- [GitHub Repository](https://github.com/astroverse/website)

- [Live Demo](https://astroverse.example.com)
