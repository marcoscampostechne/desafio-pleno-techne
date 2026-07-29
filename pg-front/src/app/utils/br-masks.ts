import { AbstractControl, ValidationErrors } from '@angular/forms';

export function onlyDigits(value: string): string {
  return value.replace(/\D/g, '');
}

/** Formata CPF como 000.000.000-00 */
export function formatCpf(value: string): string {
  const digits = onlyDigits(value).slice(0, 11);

  if (digits.length <= 3) {
    return digits;
  }
  if (digits.length <= 6) {
    return `${digits.slice(0, 3)}.${digits.slice(3)}`;
  }
  if (digits.length <= 9) {
    return `${digits.slice(0, 3)}.${digits.slice(3, 6)}.${digits.slice(6)}`;
  }
  return `${digits.slice(0, 3)}.${digits.slice(3, 6)}.${digits.slice(6, 9)}-${digits.slice(9)}`;
}

/**
 * Telefone BR adaptativo:
 * - fixo (10 dígitos): (99)9982-1229
 * - celular (11 dígitos): (99)99821-2291
 */
export function formatTelefoneBr(value: string): string {
  const digits = onlyDigits(value).slice(0, 11);

  if (digits.length === 0) {
    return '';
  }
  if (digits.length <= 2) {
    return `(${digits}`;
  }

  const ddd = digits.slice(0, 2);
  const rest = digits.slice(2);

  if (digits.length <= 6) {
    return `(${ddd})${rest}`;
  }

  if (digits.length <= 10) {
    return `(${ddd})${rest.slice(0, 4)}-${rest.slice(4)}`;
  }

  return `(${ddd})${rest.slice(0, 5)}-${rest.slice(5)}`;
}

/** Converte Date local para yyyy-MM-dd (evita deslocamento de fuso). */
export function toIsoDate(date: Date): string {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

/** Converte yyyy-MM-dd para Date local. */
export function parseIsoDate(value: string | null | undefined): Date | null {
  if (!value) {
    return null;
  }

  const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(value.trim());
  if (!match) {
    const parsed = new Date(value);
    return Number.isNaN(parsed.getTime()) ? null : parsed;
  }

  const year = Number(match[1]);
  const month = Number(match[2]) - 1;
  const day = Number(match[3]);
  return new Date(year, month, day);
}

export function formatDateBr(value: string | null | undefined): string {
  const date = parseIsoDate(value);
  if (!date) {
    return value ?? '—';
  }
  return date.toLocaleDateString('pt-BR');
}

export function cpfValidator(control: AbstractControl): ValidationErrors | null {
  const digits = onlyDigits(control.value ?? '');
  return digits.length === 11 ? null : { cpfInvalido: true };
}

export function telefoneBrValidator(control: AbstractControl): ValidationErrors | null {
  const digits = onlyDigits(control.value ?? '');
  if (!digits) {
    return null;
  }
  return digits.length === 10 || digits.length === 11 ? null : { telefoneInvalido: true };
}
