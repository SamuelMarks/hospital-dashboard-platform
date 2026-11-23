/**
 * @fileoverview Unit tests for OpenAPI client runtime classes and helpers:
 * `BaseService`, `isPlainObjectRecord`, `Configuration`, `CustomHttpParameterCodec`,
 * `IdentityHttpParameterCodec`, `provideApi`, and `OpenApiHttpParams`.
 */

import { describe, it, expect, vi } from 'vitest';
import { createEnvironmentInjector, EnvironmentInjector } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import {
  HttpClient,
  HttpContext,
  HttpHeaders,
  HttpParams,
  provideHttpClient,
} from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { BaseService, ApiRequestOptions, isPlainObjectRecord } from './api.base.service';
import { Configuration } from './configuration';
import { CustomHttpParameterCodec, IdentityHttpParameterCodec } from './encoder';
import { provideApi } from './provide-api';
import { OpenApiHttpParams, QueryParamStyle, concatHttpParamsObject } from './query.params';
import { BASE_PATH, COLLECTION_FORMATS } from './variables';
import { Param } from './param';

/**
 * Concrete subclass of `BaseService` exposing protected helper methods for unit testing.
 */
class TestableBaseService extends BaseService {
  /**
   * Exposes `canConsumeForm` for testing.
   *
   * @param consumes - Accepted MIME types.
   * @returns True when `multipart/form-data` is present.
   */
  public testCanConsumeForm(consumes: string[]): boolean {
    return this.canConsumeForm(consumes);
  }

  /**
   * Exposes `appendFormParam` for testing.
   *
   * @param formParams - Target `HttpParams` or `FormData` accumulator.
   * @param key - Form field identifier to append.
   * @param value - Primitive field value converted to string.
   * @returns Updated form parameter container.
   */
  public testAppendFormParam(
    formParams: HttpParams | FormData,
    key: string,
    value: string | number | boolean,
  ): HttpParams | FormData {
    return this.appendFormParam(formParams, key, value);
  }

  /**
   * Exposes `executeRequest` for testing.
   *
   * @param httpClient - Angular `HttpClient` transport instance.
   * @param method - Lowercase HTTP verb.
   * @param url - Fully qualified request URL.
   * @param options - Typed request options descriptor.
   * @returns Observable emitting the HTTP response stream.
   */
  public testExecuteRequest<T>(
    httpClient: HttpClient,
    method: string,
    url: string,
    options: ApiRequestOptions,
  ): Observable<unknown> {
    return this.executeRequest<T>(httpClient, method, url, options);
  }

  /**
   * Exposes `addToHttpParams` for testing.
   *
   * @param httpParams - Target `OpenApiHttpParams` builder instance.
   * @param key - Query string key name to serialize.
   * @param value - Arbitrary scalar, Date, array, or record payload.
   * @param paramStyle - OpenAPI RFC 6570 serialization style enum.
   * @param explode - Whether composite values expand into repeated entries.
   * @returns Updated `OpenApiHttpParams` builder.
   */
  public testAddToHttpParams(
    httpParams: OpenApiHttpParams,
    key: string,
    value: unknown,
    paramStyle: QueryParamStyle,
    explode: boolean,
  ): OpenApiHttpParams {
    return this.addToHttpParams(httpParams, key, value, paramStyle, explode);
  }

  /**
   * Exposes `appendOptionalFormParam`, `createFormContainer`, `setHeaderIfPresent`,
   * `setAcceptAndContentTypeHeaders`, and `resolveResponseType` for testing.
   *
   * @returns Tuple of results across form, header, and responseType helpers.
   */
  public testProtocolHelpers(): {
    readonly formParams: HttpParams | FormData;
    readonly formData: HttpParams | FormData;
    readonly headersWithValues: HttpHeaders;
    readonly headersSkipped: HttpHeaders;
    readonly types: readonly ('text' | 'json' | 'blob')[];
  } {
    let fp = this.createFormContainer(['application/x-www-form-urlencoded']);
    fp = this.appendOptionalFormParam(fp, 'present', 'yes');
    fp = this.appendOptionalFormParam(fp, 'skippedUndef', undefined);
    fp = this.appendOptionalFormParam(fp, 'skippedNull', null);

    let fd = this.createFormContainer(['multipart/form-data']);
    fd = this.appendOptionalFormParam(fd, 'file', 'blob');

    let h1 = this.setHeaderIfPresent(new HttpHeaders(), 'Accept-Language', 'es');
    h1 = this.setAcceptAndContentTypeHeaders(h1, 'application/json', ['application/json'], false);

    let h2 = this.setHeaderIfPresent(new HttpHeaders(), 'Accept-Language', undefined);
    h2 = this.setHeaderIfPresent(h2, 'X-Null', null);
    h2 = this.setAcceptAndContentTypeHeaders(h2, undefined, [], false);
    h2 = this.setAcceptAndContentTypeHeaders(h2, 'application/json', ['multipart/form-data'], true);
    const selectSpy = vi
      .spyOn(this.configuration, 'selectHeaderContentType')
      .mockReturnValueOnce(undefined);
    h2 = this.setAcceptAndContentTypeHeaders(h2, undefined, ['custom/unmatched'], false);
    selectSpy.mockRestore();

    const types = [
      this.resolveResponseType(undefined),
      this.resolveResponseType('text/csv'),
      this.resolveResponseType('application/json'),
      this.resolveResponseType('application/pdf'),
    ] as const;

    return {
      formParams: fp,
      formData: fd,
      headersWithValues: h1,
      headersSkipped: h2,
      types,
    };
  }
}

describe('OpenAPI Client Runtime', () => {
  describe('CustomHttpParameterCodec & IdentityHttpParameterCodec', () => {
    it('encodes and decodes keys and values with CustomHttpParameterCodec', () => {
      const codec = new CustomHttpParameterCodec();
      expect(codec.encodeKey('a b+c')).toBe('a%20b%2Bc');
      expect(codec.encodeValue('x/y?z=1')).toBe('x%2Fy%3Fz%3D1');
      expect(codec.decodeKey('a%20b%2Bc')).toBe('a b+c');
      expect(codec.decodeValue('x%2Fy%3Fz%3D1')).toBe('x/y?z=1');
    });

    it('passes keys and values through unchanged with IdentityHttpParameterCodec', () => {
      const codec = new IdentityHttpParameterCodec();
      expect(codec.encodeKey('raw%20key')).toBe('raw%20key');
      expect(codec.encodeValue('raw%20val')).toBe('raw%20val');
      expect(codec.decodeKey('raw%20key')).toBe('raw%20key');
      expect(codec.decodeValue('raw%20val')).toBe('raw%20val');
      expect(COLLECTION_FORMATS.csv).toBe(',');
      expect(isPlainObjectRecord({ a: 1 })).toBe(true);
      expect(isPlainObjectRecord(null)).toBe(false);
      expect(isPlainObjectRecord([1, 2])).toBe(false);
      expect(isPlainObjectRecord(new Date())).toBe(false);
      expect(isPlainObjectRecord('str')).toBe(false);
    });
  });

  describe('Configuration & standalone provideApi', () => {
    it('initializes Configuration defaults, MIME selection, credential headers, and param encoding', () => {
      const emptyCfg = new Configuration();
      expect(emptyCfg.withCredentials).toBeUndefined();
      expect(emptyCfg.lookupCredential('OAuth2PasswordBearer')).toBeUndefined();
      const cbOnlyCfg = Configuration.fromParams({ accessToken: () => 'cb-jwt' });
      expect(cbOnlyCfg.lookupCredential('OAuth2PasswordBearer')).toBe('cb-jwt');
      expect(emptyCfg.selectHeaderContentType([])).toBeUndefined();
      expect(
        emptyCfg.selectHeaderContentType(['text/plain', 'application/json; charset=utf-8']),
      ).toBe('application/json; charset=utf-8');
      expect(emptyCfg.selectHeaderContentType(['text/csv'])).toBe('text/csv');

      expect(emptyCfg.selectHeaderAccept([])).toBeUndefined();
      expect(emptyCfg.selectHeaderAccept(['text/plain', 'application/problem+json'])).toBe(
        'application/problem+json',
      );
      expect(emptyCfg.selectHeaderAccept(['application/pdf'])).toBe('application/pdf');
      expect(emptyCfg.isJsonMime('')).toBe(false);
      expect(emptyCfg.isJsonMime('application/json-patch+json')).toBe(true);
      expect(emptyCfg.isJsonMime('application/vnd.org.v1+json; version=1')).toBe(true);
      expect(emptyCfg.isJsonMime('text/html')).toBe(false);

      expect(emptyCfg.lookupCredential('missing')).toBeUndefined();
      const fnTokenCfg = Configuration.fromParams({
        credentials: { OAuth2PasswordBearer: () => 'dyn-token', StaticKey: 'stat-token' },
        accessToken: () => 'legacy-fn',
        apiKeys: { 'X-API-Key': 'k1' },
        username: 'u',
        password: 'p',
        withCredentials: true,
        encodeParam: (p: Param) => `custom:${String(p.value)}`,
      });
      expect(fnTokenCfg.lookupCredential('OAuth2PasswordBearer')).toBe('dyn-token');
      expect(fnTokenCfg.lookupCredential('StaticKey')).toBe('stat-token');
      expect(fnTokenCfg.withCredentials).toBe(true);

      let headers = new HttpHeaders();
      headers = fnTokenCfg.addCredentialToHeaders(
        'OAuth2PasswordBearer',
        'Authorization',
        headers,
        'Bearer ',
      );
      expect(headers.get('Authorization')).toBe('Bearer dyn-token');
      headers = fnTokenCfg.addCredentialToHeaders('MissingScheme', 'X-None', headers);
      expect(headers.has('X-None')).toBe(false);
      headers = fnTokenCfg.addCredentialToHeaders('StaticKey', 'X-Api', headers);
      expect(headers.get('X-Api')).toBe('stat-token');

      let queryParams = new HttpParams();
      queryParams = fnTokenCfg.addCredentialToQuery('StaticKey', 'api_key', queryParams);
      expect(queryParams.toString()).toContain('api_key=stat-token');
      const unchangedParams = fnTokenCfg.addCredentialToQuery('MissingScheme', 'noop', queryParams);
      expect(unchangedParams.toString()).toBe(queryParams.toString());

      const customEncoded = fnTokenCfg.encodeParam({
        name: 'id',
        value: 'abc',
        in: 'path',
        style: 'simple',
        explode: false,
        dataType: 'string',
        dataFormat: undefined,
      });
      expect(customEncoded).toBe('custom:abc');

      const strTokenCfg = Configuration.fromParams({ accessToken: 'plain-jwt' });
      expect(strTokenCfg.lookupCredential('OAuth2PasswordBearer')).toBe('plain-jwt');
      expect(
        strTokenCfg.encodeParam({
          name: 'empty',
          value: undefined,
          in: 'path',
          style: 'simple',
          explode: false,
          dataType: 'string',
          dataFormat: undefined,
        }),
      ).toBe('undefined');
      expect(
        strTokenCfg.encodeParam({
          name: 'dt',
          value: new Date('2026-03-01T12:00:00.000Z'),
          in: 'path',
          style: 'simple',
          explode: false,
          dataType: 'string',
          dataFormat: 'date-time',
        }),
      ).toBe(encodeURIComponent('2026-03-01T12:00:00.000Z'));
      expect(
        strTokenCfg.encodeParam({
          name: 'plainStr',
          value: 'icu/unit 1',
          in: 'path',
          style: 'simple',
          explode: false,
          dataType: 'string',
          dataFormat: undefined,
        }),
      ).toBe('icu%2Funit%201');
    });

    it('provides Configuration via standalone provideApi with string basePath or ConfigurationParameters', () => {
      TestBed.resetTestingModule();
      TestBed.configureTestingModule({
        providers: [provideHttpClient(), provideApi('https://api.hospital.org')],
      });
      const parentInjector = TestBed.inject(EnvironmentInjector);
      expect(TestBed.inject(BASE_PATH)).toBe('https://api.hospital.org');

      const childInjector = createEnvironmentInjector(
        [provideApi({ basePath: 'https://child.hospital.org', withCredentials: true })],
        parentInjector,
      );
      const childCfg = childInjector.get(Configuration);
      expect(childCfg.basePath).toBe('https://child.hospital.org');
      expect(childCfg.withCredentials).toBe(true);
      childInjector.destroy();
    });
  });

  describe('OpenApiHttpParams & concatHttpParamsObject', () => {
    it('supports withOptions, set, append, toRecord, toString, toHttpParams, and concatHttpParamsObject', () => {
      const params = OpenApiHttpParams.withOptions()
        .set('a', ['1', '2'])
        .append('a', '3')
        .append('fresh', 'init')
        .append('a', '4', { explode: true, delimiter: ',' })
        .set('arrFlat', ['p', 'q'], { explode: false, delimiter: '|' });

      expect(params.toRecord()['a']).toEqual(['1', '2', '3', '4']);
      expect(params.toRecord()['arrFlat']).toBe('p|q');
      expect(params.toString()).toContain('a=1&a=2&a=3&a=4');
      expect(params.toString()).toContain('arrFlat=p|q');

      const angularParams = params.toHttpParams();
      expect(angularParams.getAll('a')).toEqual(['1', '2', '3', '4']);
      expect(angularParams.get('arrFlat')).toBe('p|q');

      const customParams = OpenApiHttpParams.withOptions(new IdentityHttpParameterCodec(), {
        explode: false,
        delimiter: ' ',
      }).set('raw%20k', ['x', 'y']);
      expect(customParams.toRecord()['raw%20k']).toBe('x y');

      const merged = concatHttpParamsObject(
        OpenApiHttpParams.withOptions(),
        'filter',
        { dept: 'ICU', tags: ['peds', 'surg'], dt: new Date('2026-05-01T00:00:00.000Z'), count: 3 },
        ',',
      );
      expect(merged.toRecord()['filter']).toContain('dept,ICU,tags,peds,surg');
    });
  });

  describe('BaseService', () => {
    it('resolves basePath from BASE_PATH string, array, empty array, and Configuration', () => {
      TestBed.resetTestingModule();
      TestBed.configureTestingModule({ providers: [provideHttpClient()] });
      const sDefault = TestBed.runInInjectionContext(() => new TestableBaseService());
      expect(sDefault.configuration.basePath).toBe('http://localhost');

      TestBed.resetTestingModule();
      TestBed.configureTestingModule({
        providers: [
          provideHttpClient(),
          { provide: BASE_PATH, useValue: ['https://primary.hospital.org', 'https://backup'] },
        ],
      });
      const sArray = TestBed.runInInjectionContext(() => new TestableBaseService());
      expect(sArray.configuration.basePath).toBe('https://primary.hospital.org');

      TestBed.resetTestingModule();
      TestBed.configureTestingModule({
        providers: [provideHttpClient(), { provide: BASE_PATH, useValue: [] }],
      });
      const sEmptyArray = TestBed.runInInjectionContext(() => new TestableBaseService());
      expect(sEmptyArray.configuration.basePath).toBe('http://localhost');

      const customEncoder = new IdentityHttpParameterCodec();
      TestBed.resetTestingModule();
      TestBed.configureTestingModule({
        providers: [
          provideHttpClient(),
          { provide: BASE_PATH, useValue: 'https://ignored.org' },
          {
            provide: Configuration,
            useValue: Configuration.fromParams({
              basePath: 'https://configured.org',
              encoder: customEncoder,
            }),
          },
        ],
      });
      const sPreconfigured = TestBed.runInInjectionContext(() => new TestableBaseService());
      expect(sPreconfigured.configuration.basePath).toBe('https://configured.org');
      expect(sPreconfigured.encoder).toBe(customEncoder);

      TestBed.resetTestingModule();
      TestBed.configureTestingModule({
        providers: [
          provideHttpClient(),
          { provide: BASE_PATH, useValue: 'https://fallback-from-token.org' },
          { provide: Configuration, useValue: Configuration.fromParams() },
        ],
      });
      const sPartialCfg = TestBed.runInInjectionContext(() => new TestableBaseService());
      expect(sPartialCfg.configuration.basePath).toBe('https://fallback-from-token.org');
    });

    it('checks canConsumeForm and appends form parameters to HttpParams and FormData', () => {
      TestBed.resetTestingModule();
      TestBed.configureTestingModule({ providers: [provideHttpClient()] });
      const service = TestBed.runInInjectionContext(() => new TestableBaseService());
      expect(service.testCanConsumeForm(['application/json'])).toBe(false);
      expect(service.testCanConsumeForm(['application/json', 'multipart/form-data'])).toBe(true);

      const httpParams = service.testAppendFormParam(new HttpParams(), 'count', 5);
      expect(httpParams instanceof HttpParams && httpParams.get('count')).toBe('5');

      const formData = new FormData();
      const updatedForm = service.testAppendFormParam(formData, 'active', true);
      expect(updatedForm instanceof FormData && updatedForm.get('active')).toBe('true');

      const proto = service.testProtocolHelpers();
      expect(proto.formParams instanceof HttpParams && proto.formParams.get('present')).toBe('yes');
      expect(proto.formParams instanceof HttpParams && proto.formParams.has('skippedUndef')).toBe(
        false,
      );
      expect(proto.formData instanceof FormData && proto.formData.get('file')).toBe('blob');
      expect(proto.headersWithValues.get('Accept-Language')).toBe('es');
      expect(proto.headersWithValues.get('Accept')).toBe('application/json');
      expect(proto.headersWithValues.get('Content-Type')).toBe('application/json');
      expect(proto.headersSkipped.has('Accept-Language')).toBe(false);
      expect(proto.types).toEqual(['json', 'text', 'json', 'blob']);
    });

    it('dispatches executeRequest across all observe and responseType combinations', () => {
      const requestSpy = vi.fn().mockReturnValue(of('ok'));
      TestBed.resetTestingModule();
      TestBed.configureTestingModule({
        providers: [{ provide: HttpClient, useValue: { request: requestSpy } }],
      });
      const service = TestBed.runInInjectionContext(() => new TestableBaseService());
      const mockHttp = TestBed.inject(HttpClient);

      const observes: ('body' | 'response' | 'events')[] = ['body', 'response', 'events'];
      const responseTypes: ('json' | 'text' | 'blob')[] = ['json', 'text', 'blob'];

      for (const observe of observes) {
        for (const responseType of responseTypes) {
          service.testExecuteRequest(mockHttp, 'post', 'http://localhost/test', {
            body: { a: 1 },
            headers: new HttpHeaders({ 'X-Test': '1' }),
            context: new HttpContext(),
            params: new HttpParams().set('q', '1'),
            reportProgress: true,
            withCredentials: true,
            transferCache: false,
            observe,
            responseType,
          });
        }
      }

      service.testExecuteRequest(mockHttp, 'get', 'http://localhost/minimal', {});
      expect(requestSpy).toHaveBeenCalledTimes(10);
    });

    it('serializes query parameters across all QueryParamStyle and value types', () => {
      TestBed.resetTestingModule();
      TestBed.configureTestingModule({ providers: [provideHttpClient()] });
      const service = TestBed.runInInjectionContext(() => new TestableBaseService());
      let hp = OpenApiHttpParams.withOptions(service.encoder);

      hp = service.testAddToHttpParams(hp, 'emptyNull', null, QueryParamStyle.Form, true);
      hp = service.testAddToHttpParams(hp, 'emptyUndef', undefined, QueryParamStyle.Form, true);
      expect(hp.toString()).toBe('');

      expect(() =>
        service.testAddToHttpParams(
          hp,
          'deepBad',
          'not-an-object',
          QueryParamStyle.DeepObject,
          true,
        ),
      ).toThrow(/An object must be provided for key deepBad/);
      hp = service.testAddToHttpParams(
        hp,
        'deep',
        { unit: 'NICU', beds: 10 },
        QueryParamStyle.DeepObject,
        true,
      );
      expect(hp.toRecord()['deep%5Bunit%5D']).toEqual(['NICU']);

      hp = service.testAddToHttpParams(hp, 'jsonParam', { a: 1 }, QueryParamStyle.Json, false);
      expect(hp.toRecord()['jsonParam']).toEqual([encodeURIComponent('{"a":1}')]);

      hp = service.testAddToHttpParams(hp, 'prim', 42, QueryParamStyle.Form, true);
      const dt = new Date('2026-01-01T00:00:00.000Z');
      hp = service.testAddToHttpParams(hp, 'dt', dt, QueryParamStyle.Form, true);
      expect(hp.toRecord()['prim']).toEqual(['42']);
      expect(hp.toRecord()['dt']).toEqual([encodeURIComponent(dt.toISOString())]);

      hp = service.testAddToHttpParams(hp, 'arrForm', ['a', 'b'], QueryParamStyle.Form, false);
      hp = service.testAddToHttpParams(
        hp,
        'arrSpace',
        ['a', 'b'],
        QueryParamStyle.SpaceDelimited,
        false,
      );
      hp = service.testAddToHttpParams(
        hp,
        'arrPipe',
        ['a', 'b'],
        QueryParamStyle.PipeDelimited,
        false,
      );
      expect(hp.toRecord()['arrForm']).toBe('a,b');
      expect(hp.toRecord()['arrSpace']).toBe('a b');
      expect(hp.toRecord()['arrPipe']).toBe('a|b');

      hp = service.testAddToHttpParams(
        hp,
        'objFormExplode',
        { k1: 'v1', k2: 'v2' },
        QueryParamStyle.Form,
        true,
      );
      expect(hp.toRecord()['k1']).toEqual(['v1']);
      expect(hp.toRecord()['k2']).toEqual(['v2']);

      hp = service.testAddToHttpParams(
        hp,
        'objFormFlat',
        { k1: 'v1' },
        QueryParamStyle.Form,
        false,
      );
      expect(hp.toRecord()['objFormFlat']).toBe('k1,v1');

      hp = service.testAddToHttpParams(
        hp,
        'objSpace',
        { k1: 'v1' },
        QueryParamStyle.SpaceDelimited,
        false,
      );
      expect(hp.toRecord()['objSpace']).toBe('k1 v1');

      hp = service.testAddToHttpParams(
        hp,
        'objPipe',
        { k1: 'v1' },
        QueryParamStyle.PipeDelimited,
        false,
      );
      expect(hp.toRecord()['objPipe']).toBe('k1|v1');
    });
  });
});
