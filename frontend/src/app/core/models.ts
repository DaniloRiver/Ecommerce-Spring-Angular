export interface Product {
  id: number;
  name: string;
  code: string;
  description: string;
  urlImage: string;
  price: number;
  categoryId: number;
  /** null = sin control de existencias. */
  stock?: number | null;
  /** Solo llega en las rutas de administracion. */
  cost?: number | null;
}

export interface Category {
  id: number;
  name: string;
}

export type OrderState = 'PENDING' | 'CONFIRMED' | 'CANCELLED';

export interface OrderLine {
  productId: number;
  quantity: number;
  price?: number;
  totalItem?: number;
}

export interface Order {
  id: number;
  dateCreated: string;
  orderState: OrderState;
  orderProducts: OrderLine[];
  userId: number;
  totalOrderPrice: number;
}

export interface Session {
  id: number;
  token: string;
  type: 'USER' | 'ADMIN';
}

export interface NewUser {
  username: string;
  firstname: string;
  lastname: string;
  email: string;
  address: string;
  cellphone: string;
  password: string;
}

export const ORDER_STATE_LABELS: Record<OrderState, string> = {
  PENDING: 'Pendiente de pago',
  CONFIRMED: 'Confirmado',
  CANCELLED: 'Cancelado',
};
