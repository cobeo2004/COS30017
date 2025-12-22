import { ConfigModule } from '@nestjs/config';
import { Test } from '@nestjs/testing';

// Mock JWT token for testing
export const JWT_USER_TESTING =
  'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c2VyXzEyMyIsImNsZXJrSWQiOiJjbGVyazEyMyIsImVtYWlsIjoidGVzdEBleGFtcGxlLmNvbSIsIm5hbWUiOiJUZXN0IFVzZXIiLCJpYXQiOjE2MDAwMDAwMDAsImV4cCI6OTk5OTk5OTk5OX0.test-signature';

// Global test setup
beforeAll(async () => {
  // Set environment variables for testing
  process.env.JWT_USER_TESTING = JWT_USER_TESTING;
  process.env.NODE_ENV = 'test';
});

// Mock console methods to reduce noise during tests
global.console = {
  ...console,
  // Uncomment to ignore specific console methods during tests
  // log: jest.fn(),
  // debug: jest.fn(),
  // info: jest.fn(),
  // warn: jest.fn(),
  // error: jest.fn(),
};

// Helper function to create authenticated user context
export const createMockUser = (overrides?: Partial<any>) => {
  return {
    id: 'user_123',
    clerkId: 'clerk_123',
    email: 'test@example.com',
    name: 'Test User',
    avatarUrl: null,
    createdAt: new Date(),
    ...overrides,
  };
};

// Helper function to create mock JWT context
export const createMockJWTContext = (user?: any) => {
  const mockUser = user || createMockUser();
  return {
    req: {
      headers: {
        authorization: `Bearer ${JWT_USER_TESTING}`,
      },
      user: mockUser,
    },
    res: {},
  };
};

// Helper function to create mock room
export const createMockRoom = (overrides?: Partial<any>) => {
  return {
    id: 'room_123',
    name: 'Test Room',
    description: 'A test room',
    imageUrl: 'https://example.com/room.jpg',
    createdById: 'user_123',
    createdAt: new Date(),
    ...overrides,
  };
};

// Mock Prisma Service helper
export const createMockPrismaService = () => ({
  user: {
    findUnique: jest.fn(),
    findFirst: jest.fn(),
    create: jest.fn(),
    update: jest.fn(),
    delete: jest.fn(),
    findMany: jest.fn(),
  },
  room: {
    findUnique: jest.fn(),
    findFirst: jest.fn(),
    create: jest.fn(),
    update: jest.fn(),
    delete: jest.fn(),
    findMany: jest.fn(),
    count: jest.fn(),
  },
  roomMember: {
    findUnique: jest.fn(),
    findFirst: jest.fn(),
    create: jest.fn(),
    delete: jest.fn(),
    count: jest.fn(),
    findMany: jest.fn(),
  },
  deviceToken: {
    findUnique: jest.fn(),
    findFirst: jest.fn(),
    create: jest.fn(),
    delete: jest.fn(),
  },
  message: {
    findUnique: jest.fn(),
    findFirst: jest.fn(),
    create: jest.fn(),
    update: jest.fn(),
    delete: jest.fn(),
    findMany: jest.fn(),
    count: jest.fn(),
  },
  $transaction: jest.fn((callback) => callback(createMockPrismaService())),
});

// Test database cleanup helper
export const cleanupTestData = async () => {
  // This can be used to clean up test data between tests
  // Implementation depends on your testing database setup
};

// Mock date helper for consistent testing
export const mockDate = new Date('2024-01-01T00:00:00.000Z');
global.Date = jest.fn(() => mockDate) as any;
global.Date.UTC = jest.fn();
global.Date.parse = jest.fn();
global.Date.now = jest.fn(() => mockDate.getTime());
