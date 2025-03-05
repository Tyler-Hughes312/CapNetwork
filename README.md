# CapNetwork - Professional Networking Assistant

CapNetwork is a JavaFX application designed to help students and professionals manage their job applications, interviews, and networking tasks in the investment banking and consulting industries.

## Features

### Task Management
- Create and manage different types of tasks:
  - Basic tasks
  - Email tasks (with recipient, subject, and content)
  - Application tasks (with company, position, and application URL)
  - Interview tasks (with company, interviewer, and interview details)
  - Banking-specific tasks
  - Consulting-specific tasks

### Firm Management
- Maintain a list of investment banks and consulting firms
- View firm details including:
  - Divisions/Practice Areas
  - Product Groups/Industries
  - Coverage Groups
  - Interview Formats
- Search for job opportunities at selected firms
- Direct links to LinkedIn job searches and company career pages

### Career Area Specific Features
- Toggle between Investment Banking and Consulting modes
- Customized task types and firm information based on career area
- Specialized interview preparation features for each industry

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Installation
1. Clone the repository:
```bash
git clone https://github.com/yourusername/CapNetwork.git
cd CapNetwork
```

2. Build the project:
```bash
mvn clean install
```

3. Run the application:
```bash
mvn javafx:run
```

## Usage

### Managing Tasks
1. Select your career area (Investment Banking or Consulting)
2. Click the appropriate "Add Task" button
3. Fill in the task details
4. Tasks will appear in the main content area

### Managing Firms
1. Use the search field to find firms
2. Click "Add Selected Firm" to add firms to your list
3. Select a firm to view details
4. Click "Search Selected Firm" to find job opportunities

### Job Applications
1. Browse job listings for selected firms
2. Click "Add to Tasks" to create an application task
3. Track application status and deadlines

## Contributing
Contributions are welcome! Please feel free to submit a Pull Request.

## License
This project is licensed under the MIT License - see the LICENSE file for details. 