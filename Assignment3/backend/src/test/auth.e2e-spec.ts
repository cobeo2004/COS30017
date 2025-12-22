import { Test, TestingModule } from '@nestjs/testing';
import { INestApplication } from '@nestjs/common';
import { AppModule } from '../app.module';
import { PrismaService } from 'src/prisma/prisma.service';
import {
  createMockUser,
  createMockJWTContext,
  JWT_USER_TESTING,
} from './setup';

describe('Authentication E2E Tests', () => {
  let app: INestApplication;
  let prisma: PrismaService;

  beforeAll(async () => {
    const moduleFixture: TestingModule = await Test.createTestingModule({
      imports: [AppModule],
    }).compile();

    app = moduleFixture.createNestApplication();
    prisma = moduleFixture.get<PrismaService>('PrismaClient');

    await app.init();
  });

  afterAll(async () => {
    await app.close();
  });

  describe('JWT Authentication', () => {
    const mockUser = createMockUser();

    beforeEach(() => {
      jest.spyOn(prisma.user, 'findUnique').mockResolvedValue(mockUser);
    });

    it('should allow access with valid JWT token', async () => {
      const response = await request(app.getHttpServer())
        .post('/graphql')
        .set('Authorization', `Bearer ${JWT_USER_TESTING}`)
        .send({
          query: `
            query {
              getMe {
                id
                email
                name
              }
            }
          `,
        });

      expect(response.status).toBe(200);
      expect(response.body.data.getMe).toEqual({
        id: mockUser.id,
        email: mockUser.email,
        name: mockUser.name,
      });
    });

    it('should deny access without JWT token', async () => {
      const response = await request(app.getHttpServer())
        .post('/graphql')
        .send({
          query: `
            query {
              getMe {
                id
                email
              }
            }
          `,
        });

      expect(response.status).toBe(200);
      expect(response.body.errors).toBeDefined();
      expect(response.body.errors[0].message).toContain('Unauthorized');
    });

    it('should deny access with invalid JWT token', async () => {
      const response = await request(app.getHttpServer())
        .post('/graphql')
        .set('Authorization', 'Bearer invalid-token')
        .send({
          query: `
            query {
              getMe {
                id
                email
              }
            }
          `,
        });

      expect(response.status).toBe(200);
      expect(response.body.errors).toBeDefined();
      expect(response.body.errors[0].message).toContain('Unauthorized');
    });
  });

  describe('Protected Operations', () => {
    const mockUser = createMockUser();

    beforeEach(() => {
      jest.spyOn(prisma.user, 'findUnique').mockResolvedValue(mockUser);
      jest.spyOn(prisma.room, 'findMany').mockResolvedValue([]);
      jest.spyOn(prisma.room, 'findUnique').mockResolvedValue(null);
    });

    it('should allow creating room with valid JWT', async () => {
      const createRoomMutation = `
        mutation {
          createRoom(input: {
            name: "Test Room"
            description: "A test room"
          }) {
            id
            name
            description
            createdById
          }
        }
      `;

      const mockRoom = {
        id: 'room_123',
        name: 'Test Room',
        description: 'A test room',
        createdById: mockUser.id,
        createdAt: new Date(),
        imageUrl: null,
      };

      jest.spyOn(prisma.room, 'create').mockResolvedValue(mockRoom);

      const response = await request(app.getHttpServer())
        .post('/graphql')
        .set('Authorization', `Bearer ${JWT_USER_TESTING}`)
        .send({ query: createRoomMutation });

      expect(response.status).toBe(200);
      expect(response.body.data.createRoom).toEqual({
        id: mockRoom.id,
        name: mockRoom.name,
        description: mockRoom.description,
        createdById: mockRoom.createdById,
      });
    });

    it('should allow updating profile with valid JWT', async () => {
      const updateProfileMutation = `
        mutation {
          updateProfile(input: {
            name: "Updated Name"
            avatarUrl: "https://example.com/new-avatar.jpg"
          }) {
            id
            name
            avatarUrl
          }
        }
      `;

      const updatedUser = {
        ...mockUser,
        name: 'Updated Name',
        avatarUrl: 'https://example.com/new-avatar.jpg',
      };

      jest.spyOn(prisma.user, 'update').mockResolvedValue(updatedUser);

      const response = await request(app.getHttpServer())
        .post('/graphql')
        .set('Authorization', `Bearer ${JWT_USER_TESTING}`)
        .send({ query: updateProfileMutation });

      expect(response.status).toBe(200);
      expect(response.body.data.updateProfile).toEqual({
        id: updatedUser.id,
        name: updatedUser.name,
        avatarUrl: updatedUser.avatarUrl,
      });
    });

    it('should allow device token registration with valid JWT', async () => {
      const registerDeviceTokenMutation = `
        mutation {
          registerDeviceToken(input: {
            token: "test-device-token"
            platform: "android"
          }) {
            success
          }
        }
      `;

      jest.spyOn(prisma.deviceToken, 'findFirst').mockResolvedValue(null);
      jest.spyOn(prisma.deviceToken, 'create').mockResolvedValue({});

      const response = await request(app.getHttpServer())
        .post('/graphql')
        .set('Authorization', `Bearer ${JWT_USER_TESTING}`)
        .send({ query: registerDeviceTokenMutation });

      expect(response.status).toBe(200);
      expect(response.body.data.registerDeviceToken.success).toBe(true);
    });
  });

  describe('Room Operations with Authentication', () => {
    const mockUser = createMockUser();
    const mockRoom = {
      id: 'room_123',
      name: 'Test Room',
      description: 'A test room',
      createdById: mockUser.id,
      createdAt: new Date(),
    };

    beforeEach(() => {
      jest.spyOn(prisma.user, 'findUnique').mockResolvedValue(mockUser);
    });

    it('should allow joining room with valid JWT', async () => {
      const joinRoomMutation = `
        mutation {
          joinRoom(roomId: "${mockRoom.id}") {
            success
          }
        }
      `;

      jest.spyOn(prisma.room, 'findUnique').mockResolvedValue(mockRoom);
      jest.spyOn(prisma.roomMember, 'findFirst').mockResolvedValue(null);
      jest.spyOn(prisma.roomMember, 'create').mockResolvedValue({});

      const response = await request(app.getHttpServer())
        .post('/graphql')
        .set('Authorization', `Bearer ${JWT_USER_TESTING}`)
        .send({ query: joinRoomMutation });

      expect(response.status).toBe(200);
      expect(response.body.data.joinRoom.success).toBe(true);
    });

    it('should allow leaving room with valid JWT', async () => {
      const leaveRoomMutation = `
        mutation {
          leaveRoom(roomId: "${mockRoom.id}") {
            success
          }
        }
      `;

      jest.spyOn(prisma.room, 'findUnique').mockResolvedValue(mockRoom);
      jest
        .spyOn(prisma.roomMember, 'findFirst')
        .mockResolvedValue({ id: 'member_123' });
      jest.spyOn(prisma.roomMember, 'delete').mockResolvedValue({});

      const response = await request(app.getHttpServer())
        .post('/graphql')
        .set('Authorization', `Bearer ${JWT_USER_TESTING}`)
        .send({ query: leaveRoomMutation });

      expect(response.status).toBe(200);
      expect(response.body.data.leaveRoom.success).toBe(true);
    });

    it('should allow deleting own room with valid JWT', async () => {
      const deleteRoomMutation = `
        mutation {
          deleteRoom(roomId: "${mockRoom.id}") {
            id
            name
          }
        }
      `;

      jest.spyOn(prisma.room, 'findUnique').mockResolvedValue(mockRoom);
      jest.spyOn(prisma.room, 'delete').mockResolvedValue(mockRoom);

      const response = await request(app.getHttpServer())
        .post('/graphql')
        .set('Authorization', `Bearer ${JWT_USER_TESTING}`)
        .send({ query: deleteRoomMutation });

      expect(response.status).toBe(200);
      expect(response.body.data.deleteRoom).toEqual({
        id: mockRoom.id,
        name: mockRoom.name,
      });
    });
  });

  describe('Error Handling', () => {
    it('should handle malformed JWT gracefully', async () => {
      const response = await request(app.getHttpServer())
        .post('/graphql')
        .set('Authorization', 'Bearer malformed.jwt.token')
        .send({
          query: `
            query {
              getMe {
                id
                email
              }
            }
          `,
        });

      expect(response.status).toBe(200);
      expect(response.body.errors).toBeDefined();
      expect(response.body.errors[0].message).toContain('Unauthorized');
    });

    it('should handle expired JWT gracefully', async () => {
      const expiredToken =
        'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c2VyXzEyMyIsImV4cCI6MTYwMDAwMDAwMH0.expired';

      const response = await request(app.getHttpServer())
        .post('/graphql')
        .set('Authorization', `Bearer ${expiredToken}`)
        .send({
          query: `
            query {
              getMe {
                id
                email
              }
            }
          `,
        });

      expect(response.status).toBe(200);
      expect(response.body.errors).toBeDefined();
      expect(response.body.errors[0].message).toContain('Unauthorized');
    });
  });
});

// Import request function for HTTP testing
import request from 'supertest';
