import { JWTPayload } from "jose";

export type Role = "user" | "hospital" | "admin";

export type Sex = "M" | "F";

export type RequestStatus = "active" | "done";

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
  status: RequestStatus;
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

export interface Conversation {
  id: number;
  sender: { name: string };
  receiver: { name: string };
  lastMessage: string;
  createdAt: string;
}

export interface Message {
  id: number;
  senderRole: Role;
  text: string;
  createdAt: Date;
}
