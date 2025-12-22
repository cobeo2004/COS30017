import { Logger, Provider } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import * as admin from 'firebase-admin';

export class FirebaseService {
  private readonly logger = new Logger(FirebaseService.name);
  private firebaseApp: admin.app.App;
  private firebaseConfig: admin.ServiceAccount;

  constructor(private readonly configService: ConfigService) {
    this.firebaseConfig = {
      type: this.configService.get<string>('TYPE'),
      project_id: this.configService.get<string>('PROJECT_ID'),
      private_key_id: this.configService.get<string>('PRIVATE_KEY_ID'),
      private_key: this.configService
        ?.get<string>('PRIVATE_KEY')
        ?.replace(/\\\\n/g, '\\n'),
      client_email: this.configService.get<string>('CLIENT_EMAIL'),
      client_id: this.configService.get<string>('CLIENT_ID'),
      auth_uri: this.configService.get<string>('AUTH_URI'),
      token_uri: this.configService.get<string>('TOKEN_URI'),
      auth_provider_x509_cert_url:
        this.configService.get<string>('AUTH_CERT_URL'),
      client_x509_cert_url: this.configService.get<string>('CLIENT_CERT_URL'),
      universe_domain: this.configService.get<string>('UNIVERSAL_DOMAIN'),
    } as admin.ServiceAccount;
    this.firebaseApp = admin.initializeApp(this.firebaseConfig);
    this.logger.log('Firebase initialized');
  }

  getApp() {
    return this.firebaseApp;
  }
}
export const firebaseProvider: Provider = {
  provide: 'FIREBASE_APP',
  inject: [ConfigService],
  useFactory: (configService: ConfigService) => {
    return new FirebaseService(configService);
  },
};
