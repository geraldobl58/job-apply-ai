export type MatchRule = {
  id: string;
  thresholdPercentage: number;
  updatedAt: string;
};

export type ActionResult<T> =
  | { success: true; message: string; data: T }
  | { success: false; message: string };
