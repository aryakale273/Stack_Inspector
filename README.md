# Stack Inspector

Stack Inspector is a full-stack web application that allows users to visualize and interact with a stack of signed 64-bit integers. It provides a simple and interactive interface to perform stack operations while displaying the current stack state in real time.

## Tech Stack

**Frontend**
- React.js
- Vite
- JavaScript
- Tailwind CSS

**Backend**
- Java 21
- Quarkus
- REST API
- Maven

## Features

- **Push:** Add an integer value to the top of the stack.
- **Pop:** Remove and display the top element.
- **Peek:** View the top element without removing it.
- **Minimum:** Find the minimum value currently present in the stack.
- **Stack Visualization:** Display elements vertically with the top element clearly highlighted.
- **Size Tracking:** Display the current number of elements.
- **Clear Stack:** Remove all elements from the stack.
- **Input Validation:** Handle invalid inputs and values outside the 64-bit integer range.
- **Error Handling:** Display meaningful messages for invalid operations and empty-stack conditions.

## Project Structure

```text
stack-inspector/
│
├── api/
│   └── src/
│       └── main/
│           └── java/
│               └── ...
│
├── ui/
│   ├── src/
│   ├── public/
│   ├── package.json
│   └── vite.config.js
│
├── make.sh
├── README.md
└── SUBMISSION.md
```

## Getting Started

### Prerequisites

- Java 21 or newer
- Node.js 20 or newer
- npm

### Run the Backend

```bash
cd api
mvnw.cmd quarkus:dev
```

The backend runs at `http://localhost:8080`.

### Run the Frontend

Open another terminal:

```bash
cd ui
npm install
npm run dev
```

The frontend runs at `http://localhost:5173`.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/stack` | Get current stack state |
| POST | `/api/stack/push` | Push an element |
| POST | `/api/stack/pop` | Remove the top element |
| GET | `/api/stack/peek` | View the top element |
| GET | `/api/stack/min` | Get the minimum element |
| DELETE | `/api/stack` | Clear the stack |

## Data Structure

The application uses a custom stack implementation with array-based storage and minimum-value tracking.

Stack operations such as push, pop, peek and minimum retrieval are designed to work in O(1) time, with amortized O(1) insertion when the internal array grows.

## Author

Arya Kale

