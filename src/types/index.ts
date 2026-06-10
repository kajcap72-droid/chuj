export interface KnowledgeArticle {
  id: string;
  title: string;
  category: string;
  content: string;
  tags: string[];
  norm?: string;
}

export interface Cable {
  id: string;
  name: string;
  type: string;
  application: string;
  construction: string;
  tempRange: string;
  ratedVoltage: string;
  currentCapacity: string;
  availableSections: string[];
}

export interface ProtectionDevice {
  id: string;
  name: string;
  type: string;
  subtype: string;
  application: string;
  principle: string;
  connectionDiagram: string;
  commonMistakes: string[];
}

export interface SchematicDiagram {
  id: string;
  title: string;
  category: string;
  description: string;
  components: string[];
  svgContent: string;
}

export interface MeasurementEntry {
  id: string;
  date: string;
  type: string;
  value: string;
  unit: string;
  location: string;
  notes: string;
}

export interface IPRating {
  code: string;
  firstDigit: string;
  secondDigit: string;
  solidProtection: string;
  liquidProtection: string;
}

export interface SensorData {
  temperature: number;
  resistance: number;
}
