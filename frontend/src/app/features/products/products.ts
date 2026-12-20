
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Product, ProductService } from '../../core/services/product';

@Component({
  selector: 'app-products',
  imports: [CommonModule, FormsModule],
  templateUrl: './products.html',
  styleUrl: './products.css'
})
export class Products implements OnInit {
  isAdmin = localStorage.getItem('role') === 'ADMIN';
  products: Product[] = [];

  searchTerm = '';
  loading = false;
  saving = false;

  errorMessage = '';
  successMessage = '';

  showForm = false;
  isEditing = false;

  selectedProductId: number | null = null;

  productForm: Product = this.emptyProduct();

  constructor(private productService: ProductService) {}

  ngOnInit(): void {
    this.loadProducts();
  }

  emptyProduct(): Product {
    return {
      productName: '',
      description: '',
      premiumAmount: 0,
      coverageAmount: 0
    };
  }

  getProductId(product: Product): number | null {
    return product.productId ?? product.id ?? null;
  }

  loadProducts(): void {
    this.loading = true;
    this.errorMessage = '';

    this.productService.getAllProducts().subscribe({
      next: (response) => {
        this.products = response;
        this.loading = false;
      },
      error: (error) => {
        console.error('Product loading error:', error);
        this.errorMessage =
          error.error?.message || 'Unable to load products.';
        this.loading = false;
      }
    });
  }

  get filteredProducts(): Product[] {
    const search = this.searchTerm.toLowerCase();

    return this.products.filter(product =>
      product.productName.toLowerCase().includes(search) ||
      product.description.toLowerCase().includes(search)
    );
  }

  openAddForm(): void {
    this.productForm = this.emptyProduct();
    this.selectedProductId = null;
    this.isEditing = false;
    this.showForm = true;
    this.errorMessage = '';
    this.successMessage = '';
  }

  openEditForm(product: Product): void {
    const id = this.getProductId(product);

    if (id === null) {
      this.errorMessage = 'Product ID was not found.';
      return;
    }

    this.productForm = { ...product };
    this.selectedProductId = id;
    this.isEditing = true;
    this.showForm = true;
    this.errorMessage = '';
    this.successMessage = '';
  }

  closeForm(): void {
    this.showForm = false;
    this.productForm = this.emptyProduct();
    this.selectedProductId = null;
  }

  saveProduct(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (
      !this.productForm.productName.trim() ||
      !this.productForm.description.trim() ||
      this.productForm.premiumAmount <= 0 ||
      this.productForm.coverageAmount <= 0
    ) {
      this.errorMessage = 'Please enter valid product details.';
      return;
    }

    const payload: Product = {
      productName: this.productForm.productName.trim(),
      description: this.productForm.description.trim(),
      premiumAmount: Number(this.productForm.premiumAmount),
      coverageAmount: Number(this.productForm.coverageAmount)
    };

    this.saving = true;

    const request = this.isEditing && this.selectedProductId !== null
      ? this.productService.updateProduct(this.selectedProductId, payload)
      : this.productService.addProduct(payload);

    request.subscribe({
      next: () => {
        this.saving = false;
        this.closeForm();

        this.successMessage = this.isEditing
          ? 'Product updated successfully.'
          : 'Product added successfully.';

        this.loadProducts();
      },
      error: (error) => {
        console.error('Product save error:', error);
        this.saving = false;
        this.errorMessage =
          error.error?.message || 'Unable to save product.';
      }
    });
  }

  deleteProduct(product: Product): void {
    const id = this.getProductId(product);

    if (id === null) {
      this.errorMessage = 'Product ID was not found.';
      return;
    }

    const confirmed = window.confirm(
      `Are you sure you want to delete ${product.productName}?`
    );

    if (!confirmed) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    this.productService.deleteProduct(id).subscribe({
      next: () => {
        this.successMessage = 'Product deleted successfully.';
        this.loadProducts();
      },
      error: (error) => {
        console.error('Product deletion error:', error);
        this.errorMessage =
          error.error?.message || 'Unable to delete product.';
      }
    });
  }
}
