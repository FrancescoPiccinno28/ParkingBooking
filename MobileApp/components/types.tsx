
export interface ReservationAttempt {
  sagaId: string;
  buyerId: string;
  createdAt: string;
}

export interface ParkingDTO {
  id: string;
  indirizzo: string;
  providerUserId: string;
  latitude: number;
  longitude: number;
  startTime: string;
  vehicleType: string;
  tokenRequested: number;
  details: string;
  status?: string;
  reservationAttemptList: ReservationAttempt[];
}
export interface UserProfile{
    userId:string,
    nome:string,
    cognome:string,
    email:string,
    vehicle?:string,
    role?: 'CLIENT' | 'ADMIN',
}
export interface WalletDTO {
  idWallet: string;
  idUser: string;
  token: number;
  blockedTokens: TokenBlock[];
}


 export interface CardDTO {
  id: string;
  maskedNumber: string;
  expiryDate: string;
  cardType: string;
  isPreferred?: boolean;
}

interface TokenBlock {
  sagaId: string;
  amount: number;
  createdAt: string;
}
export interface TransactionDTO {
  id: string;
  cardId: string;
  cardNumber: string;
  amount: number;
  createdAt: string;
  net: number;
  purpose: string;
  updatedAt:string,
}
export interface JwtPayload {
    userId: string;
    sub: string;
    role: string;
    iat: number;
    exp: number;
  }
  export interface ReviewDto {
    score: number;
    comment: string;
    authorId: string;
    userReviewedId: string;
    authorUsername: string;
    date: string;
  }