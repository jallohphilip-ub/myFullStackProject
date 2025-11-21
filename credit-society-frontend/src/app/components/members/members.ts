import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MemberService } from '../../services/member.service';
import { Member, MemberStatus } from '../../models/member.model';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-members',
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './members.html',
  styleUrl: './members.css',
})
export class Members implements OnInit {
  members = signal<Member[]>([]);
  selectedMember = signal<Member | null>(null);
  showForm = signal(false);
  isEditing = signal(false);
  loading = signal(false);
  searchTerm = signal('');
  memberForm: FormGroup;
  memberStatuses = Object.values(MemberStatus);

  constructor(
    private memberService: MemberService,
    private fb: FormBuilder
  ) {
    this.memberForm = this.fb.group({
      firstName: ['', [Validators.required, Validators.minLength(2)]],
      lastName: ['', [Validators.required, Validators.minLength(2)]],
      email: ['', [Validators.required, Validators.email]],
      phoneNumber: ['', [Validators.required, Validators.pattern(/^[+]?[0-9]{10,15}$/)]],
      address: ['', [Validators.required, Validators.maxLength(255)]],
      dateOfBirth: ['', Validators.required],
      memberStatus: [MemberStatus.ACTIVE, Validators.required]
    });
  }

  ngOnInit() {
    this.loadMembers();
  }

  loadMembers() {
    this.loading.set(true);
    this.memberService.getAllMembers().subscribe({
      next: (members) => {
        this.members.set(members);
        this.loading.set(false);
      },
      error: (error) => {
        console.error('Error loading members:', error);
        this.loading.set(false);
        if (error.status === 401) {
          Swal.fire({
            icon: 'error',
            title: 'Authentication Failed',
            text: 'Please login again.',
            confirmButtonColor: '#dc3545'
          });
        } else {
          Swal.fire({
            icon: 'error',
            title: 'Loading Failed',
            text: 'Failed to load members. Please try again.',
            confirmButtonColor: '#dc3545'
          });
        }
      }
    });
  }

  searchMembers() {
    if (this.searchTerm().trim()) {
      this.memberService.searchMembersByName(this.searchTerm()).subscribe({
        next: (members) => {
          this.members.set(members);
          if (members.length === 0) {
            Swal.fire({
              icon: 'info',
              title: 'No Results',
              text: `No members found matching "${this.searchTerm()}"`,
              confirmButtonColor: '#007bff'
            });
          }
        },
        error: (error) => {
          console.error('Error searching members:', error);
          Swal.fire({
            icon: 'error',
            title: 'Search Failed',
            text: 'Failed to search members. Please try again.',
            confirmButtonColor: '#dc3545'
          });
        }
      });
    } else {
      this.loadMembers();
    }
  }

  openCreateForm() {
    this.selectedMember.set(null);
    this.isEditing.set(false);
    this.showForm.set(true);
    this.memberForm.reset();
    this.memberForm.patchValue({ memberStatus: MemberStatus.ACTIVE });
  }

  openEditForm(member: Member) {
    this.selectedMember.set(member);
    this.isEditing.set(true);
    this.showForm.set(true);
    this.memberForm.patchValue({
      firstName: member.firstName,
      lastName: member.lastName,
      email: member.email,
      phoneNumber: member.phoneNumber,
      address: member.address,
      dateOfBirth: member.dateOfBirth,
      memberStatus: member.memberStatus
    });
  }

  closeForm() {
    this.showForm.set(false);
    this.selectedMember.set(null);
    this.memberForm.reset();
  }

  onSubmit() {
    if (this.memberForm.valid) {
      const memberData = this.memberForm.value;
      
      // Show loading
      Swal.fire({
        title: this.isEditing() ? 'Updating Member...' : 'Creating Member...',
        allowOutsideClick: false,
        didOpen: () => {
          Swal.showLoading();
        }
      });
      
      if (this.isEditing()) {
        const memberId = this.selectedMember()?.id!;
        this.memberService.updateMember(memberId, memberData).subscribe({
          next: (updatedMember) => {
            this.loadMembers();
            this.closeForm();
            Swal.fire({
              icon: 'success',
              title: 'Success!',
              text: `${updatedMember.firstName} ${updatedMember.lastName} has been updated successfully!`,
              confirmButtonColor: '#28a745',
              timer: 3000,
              timerProgressBar: true
            });
          },
          error: (error) => {
            console.error('Error updating member:', error);
            let errorMessage = 'Failed to update member. Please try again.';
            if (error.error?.message) {
              errorMessage = error.error.message;
            }
            Swal.fire({
              icon: 'error',
              title: 'Update Failed',
              text: errorMessage,
              confirmButtonColor: '#dc3545'
            });
          }
        });
      } else {
        this.memberService.createMember(memberData).subscribe({
          next: (newMember) => {
            this.loadMembers();
            this.closeForm();
            Swal.fire({
              icon: 'success',
              title: 'Success!',
              text: `${newMember.firstName} ${newMember.lastName} has been created successfully!`,
              confirmButtonColor: '#28a745',
              timer: 3000,
              timerProgressBar: true
            });
          },
          error: (error) => {
            console.error('Error creating member:', error);
            let errorMessage = 'Failed to create member. Please try again.';
            if (error.error?.message) {
              errorMessage = error.error.message;
            }
            Swal.fire({
              icon: 'error',
              title: 'Creation Failed',
              text: errorMessage,
              confirmButtonColor: '#dc3545'
            });
          }
        });
      }
    } else {
      // Show validation errors
      Swal.fire({
        icon: 'warning',
        title: 'Validation Error',
        text: 'Please fill in all required fields correctly.',
        confirmButtonColor: '#ffc107'
      });
    }
  }

  onboardMember() {
    if (this.memberForm.valid) {
      const memberData = this.memberForm.value;
      
      // Show loading
      Swal.fire({
        title: 'Onboarding Member...',
        text: 'Creating member and setting up default accounts...',
        allowOutsideClick: false,
        didOpen: () => {
          Swal.showLoading();
        }
      });
      
      this.memberService.onboardMember(memberData).subscribe({
        next: (newMember) => {
          this.loadMembers();
          this.closeForm();
          Swal.fire({
            icon: 'success',
            title: 'Member Onboarded!',
            html: `
              <p><strong>${newMember.firstName} ${newMember.lastName}</strong> has been successfully onboarded!</p>
              <p>Member Number: <strong>${newMember.memberNumber}</strong></p>
              <p>A default savings account has been created.</p>
            `,
            confirmButtonColor: '#28a745',
            timer: 5000,
            timerProgressBar: true
          });
        },
        error: (error) => {
          console.error('Error onboarding member:', error);
          let errorMessage = 'Failed to onboard member. Please try again.';
          if (error.error?.message) {
            errorMessage = error.error.message;
          }
          Swal.fire({
            icon: 'error',
            title: 'Onboarding Failed',
            text: errorMessage,
            confirmButtonColor: '#dc3545'
          });
        }
      });
    } else {
      Swal.fire({
        icon: 'warning',
        title: 'Validation Error',
        text: 'Please fill in all required fields correctly.',
        confirmButtonColor: '#ffc107'
      });
    }
  }

  deleteMember(member: Member) {
    Swal.fire({
      title: 'Are you sure?',
      html: `
        <p>You are about to delete:</p>
        <p><strong>${member.firstName} ${member.lastName}</strong></p>
        <p>Member Number: <strong>${member.memberNumber}</strong></p>
        <p class="text-danger">This action cannot be undone!</p>
      `,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#dc3545',
      cancelButtonColor: '#6c757d',
      confirmButtonText: 'Yes, delete it!',
      cancelButtonText: 'Cancel'
    }).then((result) => {
      if (result.isConfirmed) {
        // Show loading
        Swal.fire({
          title: 'Deleting Member...',
          allowOutsideClick: false,
          didOpen: () => {
            Swal.showLoading();
          }
        });
        
        this.memberService.deleteMember(member.id!).subscribe({
          next: () => {
            this.loadMembers();
            Swal.fire({
              icon: 'success',
              title: 'Deleted!',
              text: `${member.firstName} ${member.lastName} has been deleted successfully.`,
              confirmButtonColor: '#28a745',
              timer: 3000,
              timerProgressBar: true
            });
          },
          error: (error) => {
            console.error('Error deleting member:', error);
            let errorMessage = 'Failed to delete member. Please try again.';
            if (error.error?.message) {
              errorMessage = error.error.message;
            }
            Swal.fire({
              icon: 'error',
              title: 'Deletion Failed',
              text: errorMessage,
              confirmButtonColor: '#dc3545'
            });
          }
        });
      }
    });
  }

  viewFinancialSummary(member: Member) {
    // Show loading
    Swal.fire({
      title: 'Loading Financial Summary...',
      allowOutsideClick: false,
      didOpen: () => {
        Swal.showLoading();
      }
    });
    
    this.memberService.getMemberFinancialSummary(member.id!).subscribe({
      next: (summary) => {
        console.log('Financial Summary:', summary);
        
        const formatCurrency = (amount: number) => {
          return new Intl.NumberFormat('en-US', {
            style: 'currency',
            currency: 'NLE'
          }).format(amount || 0);
        };
        
        Swal.fire({
          title: `Financial Summary`,
          html: `
            <div class="text-left">
              <h5 class="mb-3">${member.firstName} ${member.lastName}</h5>
              <p><strong>Member Number:</strong> ${member.memberNumber}</p>
              <hr>
              <div class="row">
                <div class="col-6">
                  <p><strong>Total Account Balance:</strong></p>
                  <p class="text-success h5">${formatCurrency(summary.totalAccountBalance)}</p>
                </div>
                <div class="col-6">
                  <p><strong>Total Loan Balance:</strong></p>
                  <p class="text-danger h5">${formatCurrency(summary.totalLoanBalance)}</p>
                </div>
              </div>
              <hr>
              <div class="text-center">
                <p><strong>Net Worth:</strong></p>
                <p class="h4 ${summary.netWorth >= 0 ? 'text-success' : 'text-danger'}">${formatCurrency(summary.netWorth)}</p>
              </div>
              <hr>
              <div class="row">
                <div class="col-6">
                  <p><strong>Total Accounts:</strong> ${summary.accounts?.length || 0}</p>
                </div>
                <div class="col-6">
                  <p><strong>Total Loans:</strong> ${summary.loans?.length || 0}</p>
                </div>
              </div>
            </div>
          `,
          width: '600px',
          confirmButtonColor: '#007bff',
          confirmButtonText: 'Close'
        });
      },
      error: (error) => {
        console.error('Error loading financial summary:', error);
        let errorMessage = 'Failed to load financial summary. Please try again.';
        if (error.error?.message) {
          errorMessage = error.error.message;
        }
        Swal.fire({
          icon: 'error',
          title: 'Loading Failed',
          text: errorMessage,
          confirmButtonColor: '#dc3545'
        });
      }
    });
  }
}
