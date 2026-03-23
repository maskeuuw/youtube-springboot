import axiosInstance from './axiosInstance';

export interface Category {
  categoryId: number;
  categoryName: string;
}

// Public: get all categories
export const getCategories = async (): Promise<Category[]> => {
  const response = await axiosInstance.get('/categories');
  return response.data;
};

// Admin: create category
export const createCategory = async (categoryName: string): Promise<Category> => {
  const response = await axiosInstance.post('/categories', { categoryName });
  return response.data.category;
};

// Admin: update category
export const updateCategory = async (categoryId: number, categoryName: string): Promise<Category> => {
  const response = await axiosInstance.put(`/categories/${categoryId}`, { categoryName });
  return response.data.category;
};

// Admin: delete category
export const deleteCategory = async (categoryId: number): Promise<void> => {
  await axiosInstance.delete(`/categories/${categoryId}`);
};