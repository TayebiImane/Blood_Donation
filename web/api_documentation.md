# API Contract Summary

## Data Models (TypeScript Definitions)

These are the fundamental data structures exchanged with the API.

```typescript
export type Role = "user" | "hospital" | "admin";

export type Sex = "M" | "F";

export type UrgentLevel = "LOW" | "MEDIUM" | "CRITICAL";

export interface Session extends JWTPayload {
  user: {
    id: number;
    username: string;
    email: string;
    role: Role;
  };
  accessToken: string;
}

export interface City {
  id: number;
  ville: string;
}

export interface Hospital {
  id: string;
  hospital_nom: string;
  hospital_numero: string;
}

export interface Donation {
  id: number;
  userId: number;
  applicationDate: Date;
  confirmed: boolean;
  annonce: {
    id: number;
    bloodType: string;
    hospitalId: number;
    hospital: {
      id: number;
      hospital_nom: string;
      hospital_numero: string;
    };
  };
}

export interface Donor {
  id: number;
  confirmed: boolean;
  applicationDate: Date;
  user: {
    id: number;
    username: string;
    bloodType: string;
    phoneNumber: string;
    email: string;
    sex: Sex;
  };
  annonce: {
    id: number;
    quantity: number;
  };
}

export interface User {
  id: number;
  username: null | string;
  address: null | string;
  role: Role;
  bloodType: null | string;
  score: null;
  email: string;
  phoneNumber: string;
  sex: null | Sex;
  hospitalId: null | number;
  villeId: number;
  location: {
    id: number;
    ville: string;
  };
  hospital: null | {
    id: number;
    hospital_nom: string;
    hospital_num: string;
  };
}

export interface Request {
  id: number;
  bloodType: string;
  description: string;
  urgentLevel: UrgentLevel;
  requestDate: Date;
  deadline: Date;
  quantity: number;
  location: {
    id: number;
    ville: string;
  };
  hospital: {
    id: number;
    hospital_nom: string;
    hospital_num: string;
  };
  user: {
    phoneNumber: string;
    email: string;
    address: string;
  };
}
```

---

## API Routes, Request & Response Structures

**Base URL for most endpoints:** `http://localhost:8888/api`
**Base URL for miscellaneous endpoints:** `http://localhost:8888`

### Authentication

#### `POST /auth/login`
-   **Description:** Authenticates a user and returns a session token.
-   **Request Payload:**
    ```json
    {
      "emailOrUsername": "string",
      "password": "string"
    }
    ```
-   **Response Structure:**
    ```json
    {
      "id": "number",
      "role": "user" | "hospital",
      "username": "string",
      "email": "string",
      "token": "string"
    }
    ```

### Users

#### `POST /users`
-   **Description:** Creates a new user or hospital account.
-   **Request Payload:**
    ```json
    {
      "address": "string",
      "bloodType": "string",
      "email": "string",
      "hospitalId": "string",
      "password": "string",
      "phoneNumber": "string",
      "sex": "string",
      "username": "string",
      "villeId": "string",
      "role": "user" | "hospital"
    }
    ```
-   **Response Structure:** `User` object (status 201 Created).

#### `GET /users/{id}`
-   **Description:** Retrieves a user's information by their ID.
-   **Response Structure:** `User` object.

### Annonces (Requests)

#### `POST /annonces`
-   **Description:** Creates a new blood donation request (annonce).
-   **Request Payload:**
    ```json
    {
      "bloodType": "string",
      "quantity": "string",
      "urgentLevel": "LOW" | "MEDIUM" | "CRITICAL",
      "description": "string",
      "deadline": "string",
      "userId": "number",
      "hospitalId": "number",
      "locationId": "number"
    }
    ```
-   **Response Structure:** `Request` object (status 201 Created).

#### `GET /annonces`
-   **Description:** Retrieves all blood donation requests.
-   **Response Structure:** `Request[]` (Array of `Request` objects).

#### `GET /annonces/{id}`
-   **Description:** Retrieves a single blood donation request by its ID.
-   **Response Structure:** `Request` object.

#### `GET /annonces/hospital/{hospitalId}`
-   **Description:** Retrieves all blood donation requests for a specific hospital.
-   **Response Structure:** `Request[]` (Array of `Request` objects).

### Donations

#### `POST /donations`
-   **Description:** Submits a donation for a specific request.
-   **Request Payload:**
    ```json
    {
      "userId": "number",
      "annonceId": "number"
    }
    ```
-   **Response Structure:** `Donation` object (status 201 Created).

#### `DELETE /donations/{donationId}`
-   **Description:** Cancels a donation.
-   **Response Structure:** No content (status 204 No Content).

#### `PUT /donations/{donationId}/confirm`
-   **Description:** Confirms that a donation has been received.
-   **Response Structure:** `Donation` object (status 200 OK).

#### `GET /donations/user/{id}`
-   **Description:** Retrieves all donations made by a specific user.
-   **Response Structure:** `Donation[]` (Array of `Donation` objects).

#### `GET /donations/hospital/{hospitalId}`
-   **Description:** Retrieves all donors for a specific hospital.
-   **Response Structure:** `Donor[]` (Array of `Donor` objects).

### Miscellaneous (Using `http://localhost:8888` base URL)

#### `GET /location`
-   **Description:** Retrieves a list of cities.
-   **Response Structure:** `City[]` (Array of `City` objects).

#### `GET /hospital`
-   **Description:** Retrieves a list of hospitals.
-   **Response Structure:** `Hospital[]` (Array of `Hospital` objects).