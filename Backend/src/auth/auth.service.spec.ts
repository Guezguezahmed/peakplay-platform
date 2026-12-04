import { Test, TestingModule } from '@nestjs/testing';
import { getModelToken } from '@nestjs/mongoose';
import { JwtService } from '@nestjs/jwt';
import {
  ConflictException,
  NotFoundException,
  UnauthorizedException,
} from '@nestjs/common';
import * as bcrypt from 'bcryptjs';
import { AuthService } from './auth.service';
import { User } from 'src/schemas/user.schemas';
import { UsersService } from 'src/users/users.service';
import { EmailService } from 'src/verifmail/email.service';

describe('AuthService', () => {
  let service: AuthService;

  const mockUserModel = {
    findOne: jest.fn(),
  };

  const mockJwtService = {
    sign: jest.fn().mockReturnValue('peakplay-jwt-token'),
  };

  const mockUsersService = {};
  const mockEmailService = {
    sendVerificationEmail: jest.fn(),
  };

  beforeEach(async () => {
    jest.clearAllMocks();

    const module: TestingModule = await Test.createTestingModule({
      providers: [
        AuthService,
        { provide: getModelToken(User.name), useValue: mockUserModel },
        { provide: JwtService, useValue: mockJwtService },
        { provide: UsersService, useValue: mockUsersService },
        { provide: EmailService, useValue: mockEmailService },
      ],
    }).compile();

    service = module.get<AuthService>(AuthService);
  });

  it('returns null from validateUser when user does not exist', async () => {
    mockUserModel.findOne.mockResolvedValue(null);
    await expect(
      service.validateUser('missing@example.com', 'secret'),
    ).resolves.toBeNull();
  });

  it('throws UnauthorizedException when password matches an unverified user', async () => {
    const hash = await bcrypt.hash('Password123!', 4);
    mockUserModel.findOne.mockResolvedValue({
      email: 'player@example.com',
      password: hash,
      isVerified: false,
    });

    await expect(
      service.validateUser('player@example.com', 'Password123!'),
    ).rejects.toThrow(UnauthorizedException);
  });

  it('validates verified user and strips sensitive fields', async () => {
    const hash = await bcrypt.hash('Password123!', 4);
    mockUserModel.findOne.mockResolvedValue({
      _id: 'user-1',
      email: 'coach@example.com',
      password: hash,
      isVerified: true,
      toObject: () => ({
        _id: 'user-1',
        email: 'coach@example.com',
        password: hash,
        verificationCode: '123456',
        codeExpiresAt: new Date(),
        role: 'COACH',
      }),
    });

    const result = await service.validateUser(
      'coach@example.com',
      'Password123!',
    );

    expect(result).toEqual({
      _id: 'user-1',
      email: 'coach@example.com',
      role: 'COACH',
    });
  });

  it('signs JWT payload on login', async () => {
    const res = await service.login({
      _id: { toString: () => 'user-1' },
      email: 'owner@example.com',
      role: 'OWNER',
    });

    expect(res.access_token).toBe('peakplay-jwt-token');
    expect(mockJwtService.sign).toHaveBeenCalledWith({
      email: 'owner@example.com',
      userId: 'user-1',
      role: 'OWNER',
    });
  });

  it('throws ConflictException when registering an existing email', async () => {
    mockUserModel.findOne.mockResolvedValue({ email: 'dup@example.com' });

    await expect(
      service.register({ email: 'dup@example.com', password: 'Password123!' }),
    ).rejects.toThrow(ConflictException);
  });

  it('throws NotFoundException when sending verification code to unknown email', async () => {
    mockUserModel.findOne.mockResolvedValue(null);

    await expect(
      service.sendVerificationCode('unknown@example.com'),
    ).rejects.toThrow(NotFoundException);
  });
});
