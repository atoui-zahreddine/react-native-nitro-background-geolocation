import { beforeEach, describe, expect, it, vi } from 'vitest';

const { platform, nativeConfigure } = vi.hoisted(() => ({
  platform: { OS: 'android' as 'android' | 'ios' },
  nativeConfigure: vi.fn(async () => {}),
}));

vi.mock('react-native', () => ({
  AppRegistry: { registerHeadlessTask: vi.fn(), runApplication: vi.fn() },
  Platform: platform,
}));

vi.mock('react-native-nitro-modules', () => ({
  NitroModules: {
    createHybridObject: () => ({ configure: nativeConfigure }),
  },
}));

/** Fresh module state per test: the handler flag lives at module scope. */
async function load() {
  vi.resetModules();
  const { default: BackgroundGeolocation, registerHeadlessHandler } =
    await import('../index');
  return { BackgroundGeolocation, registerHeadlessHandler };
}

const headlessWarning = (warn: { mock: { calls: unknown[][] } }) =>
  warn.mock.calls.filter(([message]) =>
    String(message).includes('no handler is registered')
  );

beforeEach(() => {
  platform.OS = 'android';
  nativeConfigure.mockClear();
  vi.restoreAllMocks();
});

describe('configure with enableHeadless', () => {
  it('warns when no headless handler is registered', async () => {
    const warn = vi.spyOn(console, 'warn').mockImplementation(() => {});
    const { BackgroundGeolocation } = await load();

    await BackgroundGeolocation.configure({
      lifecycle: { enableHeadless: true },
    });

    expect(headlessWarning(warn)).toHaveLength(1);
    expect(nativeConfigure).toHaveBeenCalledTimes(1);
  });

  it('does not warn when a handler is registered first', async () => {
    const warn = vi.spyOn(console, 'warn').mockImplementation(() => {});
    const { BackgroundGeolocation, registerHeadlessHandler } = await load();

    registerHeadlessHandler(() => {});
    await BackgroundGeolocation.configure({
      lifecycle: { enableHeadless: true },
    });

    expect(headlessWarning(warn)).toHaveLength(0);
  });

  it('does not warn when enableHeadless is not set', async () => {
    const warn = vi.spyOn(console, 'warn').mockImplementation(() => {});
    const { BackgroundGeolocation } = await load();

    await BackgroundGeolocation.configure({
      lifecycle: { stopOnTerminate: false },
    });

    expect(headlessWarning(warn)).toHaveLength(0);
  });

  it('does not give the headless warning on iOS', async () => {
    platform.OS = 'ios';
    const warn = vi.spyOn(console, 'warn').mockImplementation(() => {});
    const { BackgroundGeolocation } = await load();

    await BackgroundGeolocation.configure({
      lifecycle: { enableHeadless: true },
    });

    expect(headlessWarning(warn)).toHaveLength(0);
  });
});
