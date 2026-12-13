import {
  AfterViewInit,
  Component,
  ElementRef,
  EventEmitter,
  OnDestroy,
  Output,
  ViewChild,
  signal
} from '@angular/core';
import { BrowserMultiFormatReader, IScannerControls } from '@zxing/browser';
import { MessageModule } from 'primeng/message';

const COOLDOWN_LEITURA_MS = 1800;

@Component({
  selector: 'app-camera-scanner',
  standalone: true,
  imports: [MessageModule],
  templateUrl: './camera-scanner.component.html',
  styleUrl: './camera-scanner.component.scss'
})
export class CameraScannerComponent implements AfterViewInit, OnDestroy {
  @ViewChild('videoElement') videoElement?: ElementRef<HTMLVideoElement>;
  @Output() readonly codigoLido = new EventEmitter<string>();

  readonly erroCamera = signal<string | null>(null);
  readonly ultimoCodigo = signal<string | null>(null);

  private reader = new BrowserMultiFormatReader();
  private controls: IScannerControls | null = null;
  private ultimoTimestamp = 0;

  async ngAfterViewInit(): Promise<void> {
    await this.iniciarCamera();
  }

  ngOnDestroy(): void {
    this.pararCamera();
  }

  private async iniciarCamera(): Promise<void> {
    const video = this.videoElement?.nativeElement;
    if (!video) return;

    if (!navigator.mediaDevices?.getUserMedia) {
      this.erroCamera.set('Câmera indisponível neste navegador. Use HTTPS ou localhost.');
      return;
    }

    try {
      this.controls = await this.reader.decodeFromConstraints(
        { video: { facingMode: { ideal: 'environment' } } },
        video,
        (result) => {
          if (!result) return;
          this.processarLeitura(result.getText().trim());
        }
      );
    } catch {
      this.erroCamera.set(
        'Não foi possível acessar a câmera. Verifique a permissão do navegador e se está em HTTPS ou localhost.'
      );
    }
  }

  private processarLeitura(codigo: string): void {
    if (!codigo) return;
    const agora = Date.now();
    if (codigo === this.ultimoCodigo() && agora - this.ultimoTimestamp < COOLDOWN_LEITURA_MS) {
      return;
    }
    this.ultimoCodigo.set(codigo);
    this.ultimoTimestamp = agora;
    if (navigator.vibrate) navigator.vibrate(60);
    this.codigoLido.emit(codigo);
  }

  private pararCamera(): void {
    this.controls?.stop();
    this.controls = null;
  }
}
