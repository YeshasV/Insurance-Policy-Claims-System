
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Claim {
  claimId: number;
  claimDate: string;
  claimAmount: number;
  description: string;
  status: 'PENDING' | 'APPROVED' | 'REJECTED';
  policy: {
    policyId: number;
    customer?: {
      name: string;
    };
    insuranceProduct?: {
      productName: string;
    };
  };
}

export interface ClaimRequest {
  policyId: number;
  claimAmount: number;
  description: string;
}

@Injectable({
  providedIn: 'root'
})
export class ClaimService {

  private apiUrl = 'http://localhost:8080/api/claims';

  constructor(private http: HttpClient) {}

  getAllClaims(): Observable<Claim[]> {
    return this.http.get<Claim[]>(this.apiUrl);
  }

  getClaimById(id: number): Observable<Claim> {
    return this.http.get<Claim>(`${this.apiUrl}/${id}`);
  }

  submitClaim(claim: ClaimRequest): Observable<Claim> {
    return this.http.post<Claim>(this.apiUrl, claim);
  }

  updateClaimStatus(id: number, status: string): Observable<Claim> {
    return this.http.patch<Claim>(
      `${this.apiUrl}/${id}/status?status=${status}`,
      {}
    );
  }

  deleteClaim(id: number): Observable<string> {
    return this.http.delete(`${this.apiUrl}/${id}`, {
      responseType: 'text'
    });
  }

  getClaimsByPolicy(policyId: number): Observable<Claim[]> {
    return this.http.get<Claim[]>(
      `${this.apiUrl}/policy/${policyId}`
    );
  }
}
